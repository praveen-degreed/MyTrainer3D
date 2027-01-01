// Takes one picture of each exercise from the web player. Needs Chrome and Playwright: PW=<path to playwright-core> node capture.js
// Run it in a folder with ttf/catalog.json (the source catalog) and an empty st/ folder. Then run convert.py on st/.
const {chromium}=require(process.env.PW);const fs=require('fs');
let ids=JSON.parse(fs.readFileSync('ttf/catalog.json')).map(e=>e.id).filter(i=>!fs.existsSync(`st/${i}.png`));
if(process.argv[2])ids=ids.slice(0,+process.argv[2]);const W=+process.argv[3]||3;
const tries={};(async()=>{const b=await chromium.launch({channel:'chrome',headless:true,args:['--use-angle=metal','--enable-gpu']});
const work=async()=>{const p=await b.newPage({viewport:{width:400,height:440}});let n=0,fly=0,lastT=0,seen='';p.on('request',()=>{fly++;lastT=Date.now()});const dn=q=>{fly--;lastT=Date.now();const m=q.url().match(/clips\/(.+)-male\.bin/);if(m)seen=m[1]};p.on('requestfinished',dn);p.on('requestfailed',dn);
 const settle=async id=>{const t=Date.now();while(!(seen===id&&fly<=0&&Date.now()-lastT>700)){if(Date.now()-t>40000)throw new Error('timeout '+seen+' '+fly);await p.waitForTimeout(50)}};
 while(ids.length){const id=ids.shift(),t0=Date.now();try{
  if(n++%40===0){fly=0;seen='';await p.goto('about:blank');await p.goto('https://cihataykas.github.io/talktofit-3d-exercises/#'+id+'/male',{waitUntil:'networkidle',timeout:60000});
   await p.addStyleTag({content:'#library,#top,#bottom,#message{opacity:0!important;pointer-events:none!important}html,body,main{background:transparent!important}body{display:block!important}#library{display:none!important}main,#stage{position:fixed!important;inset:0!important;width:400px!important;height:440px!important}'});await p.waitForTimeout(2500)}
  else await p.evaluate(id=>{location.hash='#'+id+'/male'},id);
  await settle(id);const pk=await p.evaluate(async id=>{const r=await fetch('data/clips/'+id+'-male.bin').then(r=>r.ok?r:fetch('clips/'+id+'-male.bin'));const a=await r.arrayBuffer();const d=new DataView(a),s=d.getUint32(4,true);const h=JSON.parse(new TextDecoder().decode(new Uint8Array(a,8,s-8)).replace(/[\0 ]+$/,''));const [o,n]=h.layout.depth;const f=new Float32Array(a.slice(s+o,s+o+n));let m=0;f.forEach((v,i)=>{if(v>f[m]+1e-4)m=i});return [m,a.byteLength,f.length]},id);
  await settle(id);const fr=await p.evaluate(()=>document.getElementById('frame').textContent);if(+fr.split('/')[1]!==pk[2])throw new Error('frames '+fr+' '+pk[2]);
  const title=await p.evaluate(v=>{const t=document.getElementById('time');t.value=v;t.dispatchEvent(new Event('input'));return new Promise(r=>requestAnimationFrame(()=>requestAnimationFrame(()=>r(document.title+'|'+location.hash+'|'+(document.querySelector('#top')||{}).innerText))))},Math.round(pk[0]*14/32));
  await p.screenshot({path:`st/${id}.png`,omitBackground:true});
  if(process.argv[2])console.log(id,pk.join(' '),Date.now()-t0,title.replace(/\n/g,' ').slice(0,120));
 }catch(e){console.log('ERR',id,e.message.slice(0,90));n=0;tries[id]=(tries[id]||0)+1;if(tries[id]<4)ids.push(id)}}};
await Promise.all(Array.from({length:W},work));await b.close();console.log('done',fs.readdirSync('st').length)})();
