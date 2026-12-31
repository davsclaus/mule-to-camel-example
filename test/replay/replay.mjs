// Replays the recorded cases of one app: sends the request, plays the called systems, compares every call and the answer.
import {createRequire} from 'module'; import fs from 'fs'; import http from 'http'; import util from 'util';
const yaml=createRequire(import.meta.url)('js-yaml');
const [,,app,only,outf]=process.argv;
const d=yaml.load(fs.readFileSync(new URL(`${process.env.CASES||'cases'}/${app}.yaml`,import.meta.url),'utf8'),{schema:yaml.JSON_SCHEMA});
const z=ms=>new Promise(r=>setTimeout(r,ms)); let calls=[],plan=[];
const sp=()=>new Intl.DateTimeFormat('en-CA',{timeZone:'America/Sao_Paulo'}).format(new Date());
const val=(e,a)=>{ if(typeof e==='string'&&/^citrus:currentDate/.test(e)) return a===sp(); if(typeof e==='string'&&/^@.*@$/.test(e)){ if(/notEmpty/.test(e))return a!=null&&a!==''; if(/ignore/.test(e))return true; const m=/^@matches\('(.*)'\)@$/.exec(e); if(m)return new RegExp('^'+m[1]+'$').test(String(a)); return false;} 
 if(Array.isArray(e))return Array.isArray(a)&&e.length===a.length&&e.every((x,i)=>val(x,a[i])); if(e&&typeof e==='object')return !!a&&typeof a==='object'&&!Array.isArray(a)&&Object.keys({...e,...a}).every(k=>k in e&&k in a&&val(e[k],a[k])); return e===a;};
const body=t=>{try{return JSON.parse(t)}catch{return t===''?undefined:t}};
const servers={};
for(const [n,s] of Object.entries(d.servers||{})) servers[n]={port:s.port,srv:null};
const up=n=>new Promise((r,j)=>{const s=servers[n]; if(s.srv)return r(); s.srv=http.createServer((q,p)=>{let t='';q.setEncoding('utf8');q.on('data',x=>t+=x).on('end',async()=>{const i=plan.findIndex(b=>b.server===n&&b.left>0); const c={server:n,method:q.method,path:q.url,headers:q.headers,body:t}; const b=plan[i]; calls.push({c,b}); if(!b){p.writeHead(599);return p.end()} b.left--; const R=b.respond; if(R.delay) await z(R.delay); if(p.destroyed)return; let o=R.body; const raw=typeof o==='string'; const h={...(o!==undefined&&o!==null?{'content-type':'application/json'}:{}),...(R.headers||{})}; p.writeHead(+R.status,h); p.end(o===undefined||o===null?'':raw?o:JSON.stringify(o))})}).listen(s.port,r).on('error',j)});
const down=n=>new Promise(r=>{const s=servers[n]; if(!s.srv)return r(); s.srv.closeAllConnections(); s.srv.close(()=>{s.srv=null;r()})});
const res=[]; 
for(const c of d.cases){ if(only&&only!=='all'&&!only.split(',').includes(c.id))continue; calls=[]; plan=[]; const err=[];
 const dn=new Set((c.backend||[]).filter(b=>b.down).map(b=>b.server)); for(const n of Object.keys(servers)) await(dn.has(n)?down(n):up(n));
 for(const b of c.backend||[]) if(b.method) plan.push({...b,left:b.times||1});
 const w=c.when; const raw=typeof w.body==='string'; const h={...(w.headers||{})}; if(w.body!==undefined&&!Object.keys(h).some(k=>/content-type/i.test(k)))h['Content-Type']='application/json';
 const q=w.query?'?'+(typeof w.query==='string'?w.query:new URLSearchParams(w.query)):''; let r,t; const t0=Date.now();
 try{ r=await fetch(`http://localhost:${d.port||w.port||{'student-app-xapi':8081,'enrollment-papi':8082,'studio-sapi':8083,'finerp-sapi':8084,'payments-sapi':8085}[app]}${w.path}${q}`,{method:w.method,headers:h,redirect:'manual',body:w.body===undefined?undefined:raw?w.body:JSON.stringify(w.body)}); t=await r.text();}catch(e){err.push('request failed '+e)}
 if((c.backend||[]).some(b=>b.noCall)) await z(150);
 for(const {c:k,b} of calls){ if(!b){err.push(`unexpected call ${k.server} ${k.method} ${k.path}`);continue}
  if(k.method!==b.method||k.path!==b.path) err.push(`call ${k.method} ${k.path}, expected ${b.method} ${b.path}`);
  for(const [n,v] of Object.entries(b.headers||{})) if(!val(v,k.headers[n.toLowerCase()])) err.push(`call header ${n}=${k.headers[n.toLowerCase()]}, expected ${v}`);
  if(b.body!==undefined&&!val(b.body,body(k.body))) err.push(`call body ${k.path} ${k.body} expected ${JSON.stringify(b.body)}`);}
 for(const b of plan) if(b.left>0) err.push(`missing call ${b.server} ${b.method} ${b.path} (${b.left})`);
 const T=c.then; if(r){ if(T.error){ if(r.status<400) err.push(`status ${r.status}, expected an error`)} else { if(r.status!==+T.status) err.push(`status ${r.status}, expected ${T.status}: ${t.slice(0,300)}`);
   for(const [n,v] of Object.entries(T.headers||{})) if(!val(v,r.headers.get(n))) err.push(`header ${n}=${r.headers.get(n)}, expected ${v}`);
   if(T.body!==undefined&&!val(T.body,body(t))) err.push(`answer ${t.slice(0,600)} expected ${JSON.stringify(T.body)}`);}}
 res.push({id:c.id,title:c.title,ok:!err.length,ms:Date.now()-t0,status:r?.status,answer:t,error:!!T.error,err}); if(err.length) console.log('FAIL',c.id,c.title,'\n   ',err.join('\n    ').slice(0,1400)); }
for(const n of Object.keys(servers)) await down(n);
console.log(`${app} ${process.env.CASES||'cases'}: ${res.filter(x=>x.ok).length} of ${res.length} passed`); if(outf) fs.writeFileSync(outf,JSON.stringify(res,null,1)); process.exit(0);
