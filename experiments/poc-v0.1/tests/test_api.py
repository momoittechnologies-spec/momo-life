import unittest, tempfile, threading, sys, json, urllib.request, urllib.error
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'app'))
from server import make_server
class API(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory(); self.s=make_server(Path(self.tmp.name)/'test.sqlite3',0); self.thread=threading.Thread(target=lambda:self.s.serve_forever(poll_interval=0.05),daemon=True); self.thread.start(); self.url=f'http://127.0.0.1:{self.s.server_port}/api/'
    def tearDown(self): self.s.shutdown(); self.s.server_close(); self.thread.join(); self.tmp.cleanup()
    def req(self,path,method='GET',data=None,who='a',headers=None):
        h={'Authorization':f'Bearer demo-{who}-token'} if who else {}; h.update(headers or {}); b=None
        if data is not None: b=json.dumps(data).encode(); h['Content-Type']='application/json'
        r=urllib.request.Request(self.url+path,data=b,headers=h,method=method)
        try:
            with urllib.request.urlopen(r,timeout=3) as f: return f.status,json.load(f)
        except urllib.error.HTTPError as e:
            with e:
                return e.code,json.load(e)
    def draft(self,source='Remind me to buy rice on 2020-01-01T10:00:00+05:30'):
        code,d=self.req('capture','POST',{'source':source}); self.assertEqual(code,201);return d
    def confirm(self,d,**over):
        data={k:d[k] for k in ('kind','title','due_at','amount_paise')};data.update(over);return self.req('drafts/'+d['id']+'/confirm','POST',data)
    def record(self):
        d=self.draft();code,r=self.confirm(d); self.assertEqual(code,200);return r
    def test_01_requires_demo_token(self): self.assertEqual(self.req('records',who=None)[0],401)
    def test_02_draft_not_record(self): self.draft();self.assertEqual(self.req('records')[1],[])
    def test_03_confirm_and_due(self):
        r=self.record();self.assertEqual(r['due_at'],'2020-01-01T04:30:00+00:00');self.assertEqual(self.req('due')[1][0]['id'],r['id'])
    def test_04_confirm_replay(self):
        d=self.draft();r=self.confirm(d)[1];self.assertEqual(self.confirm(d)[1]['id'],r['id']);self.assertEqual(len(self.req('records')[1]),1)
    def test_05_reject(self):
        d=self.draft();self.assertEqual(self.req('drafts/'+d['id']+'/reject','POST')[0],200);self.assertEqual(self.confirm(d)[0],409)
    def test_06_ambiguous_date(self): self.assertEqual(self.confirm(self.draft('Remind me tomorrow'))[0],400)
    def test_07_naive_time(self): self.assertEqual(self.confirm(self.draft(),due_at='2027-01-10T10:00:00')[0],400)
    def test_08_telugu_amount(self):
        d=self.draft('స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను');self.assertEqual(d['kind'],'loan');self.assertEqual(d['amount_paise'],200000);self.assertEqual(self.confirm(d)[0],200)
    def test_09_owner_isolation(self):
        r=self.record(); self.assertEqual(self.req('records',who='b')[1],[]);self.assertEqual(self.req('records/'+r['id'],who='b')[0],404);self.assertEqual(self.req('records/'+r['id'],'PATCH',{'action':'delete','version':1},who='b')[0],404)
    def test_10_draft_isolation(self):
        d=self.draft(); self.assertEqual(self.req('drafts/'+d['id']+'/confirm','POST',{'kind':'memory','title':'x'},who='b')[0],404)
    def test_11_conflict_and_completion(self):
        r=self.record();p='records/'+r['id'];self.assertEqual(self.req(p,'PATCH',{'action':'complete','version':1})[1]['status'],'completed');self.assertEqual(self.req(p,'PATCH',{'action':'delete','version':1})[0],409);self.assertEqual(self.req('due')[1],[])
    def test_12_delete_tombstone(self):
        r=self.record();p='records/'+r['id'];self.assertEqual(self.req(p,'PATCH',{'action':'delete','version':1})[0],200);self.assertEqual(self.req(p)[0],404);self.assertEqual(self.req('records')[1],[])
    def test_13_search(self): self.record();self.assertEqual(len(self.req('records?q=RICE')[1]),1);self.assertEqual(self.req('records?q=zzz')[1],[])
    def test_14_reschedule(self):
        r=self.record();self.assertEqual(self.req('records/'+r['id'],'PATCH',{'action':'reschedule','version':1,'due_at':'2099-01-01T10:00:00+05:30'})[0],200);self.assertEqual(self.req('due')[1],[])
    def test_15_injection_rejected(self): self.assertEqual(self.req('capture','POST',{'source':'x','owner_id':'demo-b'})[0],400)
    def test_16_invalid_amount(self): self.assertEqual(self.confirm(self.draft('lent money'),amount_paise=-100)[0],400)
    def test_17_cross_origin(self): self.assertEqual(self.req('records',headers={'Origin':'https://evil.example'})[0],403)
    def test_18_persistence(self):
        r=self.record(); from core import Store; s=Store(Path(self.tmp.name)/'test.sqlite3');self.assertEqual(s.detail('demo-a',r['id'])['id'],r['id'])
    def test_19_cancel(self):
        r=self.record();self.assertEqual(self.req('records/'+r['id'],'PATCH',{'action':'cancel','version':1})[1]['status'],'cancelled');self.assertEqual(self.req('due')[1],[])
    def test_20_invalid_kind(self): self.assertEqual(self.confirm(self.draft(),kind=[])[0],400)
if __name__=='__main__': unittest.main(verbosity=2)
