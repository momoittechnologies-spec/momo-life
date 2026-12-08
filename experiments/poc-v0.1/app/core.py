"""Synthetic-only, deterministic reference implementation. No production security claims."""
from datetime import datetime, timezone
from pathlib import Path
import sqlite3, re, uuid
from contextlib import contextmanager

SCHEMA=Path(__file__).with_name('schema.sql').read_text(encoding='utf-8')
KINDS={'memory','task','renewal','loan'}
class Problem(Exception):
    def __init__(self,status,message): self.status=status; self.message=message

def now(): return datetime.now(timezone.utc).isoformat(timespec='seconds')
def uid(): return str(uuid.uuid4())
def text(value,name,maxlen=500):
    if not isinstance(value,str) or not value.strip() or len(value)>maxlen: raise Problem(400,f'{name} must be nonempty text (max {maxlen})')
    return value.strip()
def date(value):
    if value is None: return None
    if not isinstance(value,str): raise Problem(400,'due_at must be ISO 8601 with timezone or null')
    try:
        d=datetime.fromisoformat(value.replace('Z','+00:00'))
        if d.tzinfo is None or d.utcoffset() is None: raise ValueError()
        return d.astimezone(timezone.utc).isoformat(timespec='seconds')
    except (ValueError,OverflowError): raise Problem(400,'due_at must be ISO 8601 with timezone or null')
def fields(data,allowed,required=()):
    if not isinstance(data,dict) or set(data)-set(allowed) or set(required)-set(data): raise Problem(400,'Invalid or missing fields')
def values(data):
    kind=data.get('kind'); title=text(data.get('title'),'title',160); due=date(data.get('due_at')); amount=data.get('amount_paise')
    if not isinstance(kind,str) or kind not in KINDS: raise Problem(400,'Unknown kind')
    if amount is not None and (type(amount) is not int or not 0<=amount<=10**12): raise Problem(400,'Invalid amount_paise')
    if kind=='loan' and amount is None: raise Problem(400,'Loan requires amount; enter 0 explicitly if intended')
    if kind=='memory' and due is not None: raise Problem(400,'Memory cannot have a due date; choose task instead')
    if kind in ('task','renewal') and due is None: raise Problem(400,'Confirm an exact due date and timezone first')
    return kind,title,due,amount

def parse(source):
    s=source.lower(); kind='memory'; amount=None; due=None
    if any(x in s for x in ('lent','loan','అప్పు','ఇచ్చాను')): kind='loan'
    elif any(x in s for x in ('renew','insurance','recharge','బీమా','రీచార్జ్')): kind='renewal'
    elif any(x in s for x in ('remind','wedding','appointment','buy','గుర్తు','పెళ్లి','కొనాలి')): kind='task'
    m=re.search(r'(?:₹|rs\.?\s*|inr\s*)([0-9][0-9,]*)(?:\.([0-9]{1,2}))?',s)
    if m:
        try:
            amount=int(m[1].replace(',',''))*100+int((m[2] or '').ljust(2,'0'))
            if amount>10**12: amount=None
        except ValueError: pass
    m=re.search(r'\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(?::\d{2})?(?:Z|[+-]\d{2}:\d{2})',source)
    if m and kind!='memory':
        try: due=date(m[0])
        except Problem: pass
    return {'kind':kind,'title':source[:160], 'due_at':due,'amount_paise':amount}

class Store:
    def __init__(self,path):
        self.path=str(path)
        with self.connect() as c: c.executescript(SCHEMA)
    @contextmanager
    def connect(self):
        c=sqlite3.connect(self.path,timeout=5); c.row_factory=sqlite3.Row; c.execute('PRAGMA foreign_keys=ON')
        try:
            with c: yield c
        finally: c.close()
    def owner(self,c,table,owner,id):
        assert table in ('drafts','records')
        r=c.execute(f'SELECT * FROM {table} WHERE id=? AND owner_id=?',(id,owner)).fetchone()
        if not r or ('status' in r.keys() and r['status']=='deleted'): raise Problem(404,'Not found')
        return dict(r)
    def capture(self,owner,data):
        fields(data,('source',),('source',)); source=text(data['source'],'source',4000); v=parse(source); id=uid()
        with self.connect() as c:
            c.execute('INSERT INTO drafts(id,owner_id,source,kind,title,due_at,amount_paise,created_at) VALUES(?,?,?,?,?,?,?,?)',(id,owner,source,v['kind'],v['title'],v['due_at'],v['amount_paise'],now()))
            d=self.owner(c,'drafts',owner,id)
        return {**d,'needs_review':True,'parser':'deterministic demo; no AI model'}
    def confirm(self,owner,id,data):
        fields(data,('kind','title','due_at','amount_paise'),('kind','title'))
        with self.connect() as c:
            c.execute('BEGIN IMMEDIATE'); d=self.owner(c,'drafts',owner,id)
            if d['status']=='confirmed': return self.owner(c,'records',owner,d['record_id'])
            if d['status']!='pending': raise Problem(409,'Draft is not pending')
            kind,title,due,amount=values(data); rid=uid(); stamp=now()
            c.execute('INSERT INTO records(id,owner_id,draft_id,kind,title,due_at,amount_paise,status,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?,?,?)',(rid,owner,id,kind,title,due,amount,'active',stamp,stamp))
            c.execute("UPDATE drafts SET status='confirmed',record_id=? WHERE id=?",(rid,id)); self.log(c,owner,rid,'confirmed')
            return self.owner(c,'records',owner,rid)
    def reject(self,owner,id):
        with self.connect() as c:
            c.execute('BEGIN IMMEDIATE'); d=self.owner(c,'drafts',owner,id)
            if d['status']=='confirmed': raise Problem(409,'Already confirmed')
            c.execute("UPDATE drafts SET status='rejected' WHERE id=?",(id,))
            return {'status':'rejected'}
    def log(self,c,owner,id,action): c.execute('INSERT INTO audit(owner_id,record_id,action,at) VALUES(?,?,?,?)',(owner,id,action,now()))
    def list(self,owner,q='',due_only=False):
        with self.connect() as c:
            rows=c.execute("SELECT * FROM records WHERE owner_id=? AND status!='deleted' ORDER BY created_at DESC,id",(owner,)).fetchall()
        return [dict(r) for r in rows if (not q or q.casefold() in r['title'].casefold()) and (not due_only or (r['status']=='active' and r['due_at'] and r['due_at']<=now()))]
    def detail(self,owner,id):
        with self.connect() as c: return self.owner(c,'records',owner,id)
    def update(self,owner,id,data):
        fields(data,('version','action','title','due_at','amount_paise'),('version','action'))
        action=data['action']; version=data['version']
        if type(version) is not int or action not in ('edit','complete','cancel','reschedule','delete'): raise Problem(400,'Invalid action or version')
        if action not in ('edit','reschedule') and set(data)-{'version','action'}: raise Problem(400,'Unexpected action fields')
        if action=='reschedule' and set(data)!={'version','action','due_at'}: raise Problem(400,'Reschedule requires due_at only')
        with self.connect() as c:
            c.execute('BEGIN IMMEDIATE'); r=self.owner(c,'records',owner,id)
            if r['version']!=version: raise Problem(409,'Version conflict; refresh first')
            status=r['status']; title=r['title']; due=r['due_at']; amount=r['amount_paise']
            if action in ('complete','cancel','reschedule') and (status!='active' or r['kind']=='memory'): raise Problem(409,'Action not valid for record')
            if action=='edit' or action=='reschedule':
                _,title,due,amount=values({**r,**{k:v for k,v in data.items() if k in ('title','due_at','amount_paise')}})
                if action=='reschedule' and not due: raise Problem(400,'Reschedule requires due_at')
            else: status={'complete':'completed','cancel':'cancelled','delete':'deleted'}[action]
            c.execute('UPDATE records SET title=?,due_at=?,amount_paise=?,status=?,version=version+1,updated_at=? WHERE id=? AND owner_id=?',(title,due,amount,status,now(),id,owner)); self.log(c,owner,id,action)
            if status=='deleted': return {'id':id,'status':'deleted','version':version+1}
            return self.owner(c,'records',owner,id)
