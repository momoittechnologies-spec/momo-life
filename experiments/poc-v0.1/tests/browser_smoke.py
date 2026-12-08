"""Optional browser check; install Playwright + Chromium separately."""
import tempfile,threading,sys,shutil
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'app'))
from server import make_server
from playwright.sync_api import sync_playwright,expect
with tempfile.TemporaryDirectory() as t:
    server=make_server(Path(t)/'test.sqlite3',0); thread=threading.Thread(target=lambda:server.serve_forever(poll_interval=.05),daemon=True);thread.start()
    try:
        with sync_playwright() as p:
            browser=p.chromium.launch(headless=True, executable_path=shutil.which('chromium')); page=browser.new_page(viewport={'width':390,'height':844}); page.on('pageerror',lambda e:print('PAGE ERROR:',e)); page.goto(f'http://127.0.0.1:{server.server_port}/')
            page.locator('#extract').click();expect(page.locator('#review')).to_be_visible();expect(page.locator('#kind')).to_have_value('renewal');page.locator('#confirm').click();expect(page.locator('#records')).to_contain_text('bike insurance');
            page.locator('#profile').select_option('demo-b');expect(page.locator('#records')).to_have_text('No matching records.');page.locator('#profile').select_option('demo-a');expect(page.locator('#records')).to_contain_text('bike insurance');
            page.get_by_role('button',name='Complete',exact=True).click();expect(page.locator('#records')).to_contain_text('completed');page.reload();expect(page.locator('#records')).to_contain_text('completed');
            page.screenshot(path=str(Path(__file__).resolve().parents[1]/'docs'/'browser-preview.png'),full_page=True);browser.close();print('PASS: mobile-width capture, confirm, profile switch, complete and reload persistence.')
    finally:server.shutdown();server.server_close();thread.join()
