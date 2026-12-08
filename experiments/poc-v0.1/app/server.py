from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse, parse_qs
import argparse, json, re
from core import Store, Problem
ROOT=Path(__file__).resolve().parents[1]
TOKENS={'demo-a-token':'demo-a','demo-b-token':'demo-b'}
class Handler(BaseHTTPRequestHandler):
    def reply(self,status,data,kind='application/json; charset=utf-8'):
        body=json.dumps(data,ensure_ascii=False).encode() if kind.startswith('application/json') else data
        self.send_response(status); self.send_header('Content-Type',kind); self.send_header('Content-Length',str(len(body))); self.send_header('Cache-Control','no-store'); self.send_header('X-Content-Type-Options','nosniff'); self.send_header('Referrer-Policy','no-referrer'); self.send_header('Content-Security-Policy',"default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self'; frame-ancestors 'none'; base-uri 'none'"); self.end_headers(); self.wfile.write(body)
    def body(self):
        if self.headers.get('Content-Type','').split(';')[0]!='application/json': raise Problem(415,'Use application/json')
        try: n=int(self.headers.get('Content-Length','0'))
        except ValueError: raise Problem(400,'Invalid length')
        if not 0<n<=20000: raise Problem(413,'Invalid body length')
        try: return json.loads(self.rfile.read(n))
        except (ValueError,UnicodeDecodeError): raise Problem(400,'Invalid JSON')
    def dispatch(self):
        port=self.server.server_port; host=self.headers.get('Host','')
        if host not in (f'127.0.0.1:{port}',f'localhost:{port}'): raise Problem(403,'Loopback host only')
        if self.headers.get('Origin') not in (None,f'http://127.0.0.1:{port}',f'http://localhost:{port}'): raise Problem(403,'Cross-origin request denied')
        p=urlparse(self.path); path=p.path; method=self.command
        static={'/':('app/index.html','text/html; charset=utf-8'),'/ui.js':('app/ui.js','text/javascript; charset=utf-8'),'/style.css':('app/style.css','text/css; charset=utf-8'),'/logo.png':('assets/logo.png','image/png')}
        if method=='GET' and path in static:
            f,m=static[path]; return self.reply(200,(ROOT/f).read_bytes(),m)
        if path=='/api/health' and method=='GET': return self.reply(200,{'status':'ok','mode':'synthetic-only'})
        owner=TOKENS.get(self.headers.get('Authorization','').removeprefix('Bearer ')) if self.headers.get('Authorization','').startswith('Bearer ') else None
        if not owner: raise Problem(401,'Demo token required')
        s=self.server.store
        if path=='/api/capture' and method=='POST': return self.reply(201,s.capture(owner,self.body()))
        if path=='/api/records' and method=='GET': return self.reply(200,s.list(owner,parse_qs(p.query).get('q',[''])[0]))
        if path=='/api/due' and method=='GET': return self.reply(200,s.list(owner,due_only=True))
        m=re.fullmatch(r'/api/drafts/([a-f0-9-]+)/(?P<action>confirm|reject)',path)
        if m and method=='POST':
            return self.reply(200,s.confirm(owner,m[1],self.body()) if m['action']=='confirm' else s.reject(owner,m[1]))
        m=re.fullmatch(r'/api/records/([a-f0-9-]+)',path)
        if m and method=='GET': return self.reply(200,s.detail(owner,m[1]))
        if m and method=='PATCH': return self.reply(200,s.update(owner,m[1],self.body()))
        raise Problem(404,'Not found')
    def handle_method(self):
        try: self.dispatch()
        except Problem as e: self.reply(e.status,{'error':e.message})
        except Exception: self.reply(500,{'error':'Unexpected demo error'})
    do_GET=do_POST=do_PATCH=handle_method
    def log_message(self,*args): pass

def make_server(db,port=8765):
    server=ThreadingHTTPServer(('127.0.0.1',port),Handler); server.store=Store(db); return server
if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--port',type=int,default=8765); p.add_argument('--db',default=str(ROOT/'demo.sqlite3')); a=p.parse_args(); s=make_server(a.db,a.port)
    print(f'SYNTHETIC ONLY: http://127.0.0.1:{s.server_port}',flush=True)
    try: s.serve_forever()
    except KeyboardInterrupt: pass
    finally: s.server_close()
