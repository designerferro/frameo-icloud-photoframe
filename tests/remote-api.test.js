'use strict';
const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const vm=require('node:vm');
const source=fs.readFileSync(require('node:path').join(__dirname,'../assets/app.js'),'utf8').split('function show(page)')[0];
function harness(){
 let now=0,next=0;const timers=new Map();
 const context={AbortController,document:{},setTimeout:(fn,ms)=>{timers.set(++next,{fn,at:now+ms});return next;},clearTimeout:id=>timers.delete(id)};
 vm.createContext(context);vm.runInContext(source,context);
 return {context,timers,advance(ms){now+=ms;for(const [id,t] of timers)if(t.at<=now){timers.delete(id);t.fn();}},api:path=>vm.runInContext(`api(${JSON.stringify(path)},{})`,context)};
}
for(const path of ['/api/login','/api/credentials'])test(path+' accepts a response after the previous 15-second limit',async()=>{
 const h=harness();let respond,signal;
 h.context.fetch=(_,options)=>{signal=options.signal;return new Promise(resolve=>{respond=resolve;});};
 const pending=h.api(path);h.advance(18108);assert.equal(signal.aborted,false);
 respond({ok:true,json:async()=>({ok:true})});assert.equal((await pending).ok,true);assert.equal(h.timers.size,0);
});
test('credential timeout explains possible persistence; normal requests retain 15 seconds',async()=>{
 for(const [path,limit,pattern] of [['/api/credentials',120000,/podem já ter sido guardados/],['/api/state',15000,/Verifica a ligação/]]){
  const h=harness();h.context.fetch=(_,options)=>new Promise((_,reject)=>options.signal.addEventListener('abort',()=>reject(new Error('aborted'))));
  const pending=h.api(path);const check=assert.rejects(pending,pattern);h.advance(limit);await check;assert.equal(h.timers.size,0);
 }
});

test('seasonal panel loads settings, saves selections and previews one scene on demand',async()=>{
 const settings={mode:1,enabled:15,frequency:1,intensity:0};
 const items=new Map();
 const element=id=>{
  if(!items.has(id)) items.set(id,{
   id,hidden:true,events:{},addEventListener(type,action){this.events[type]=action;},
   removeAttribute(name){delete this[name];},focus(){}
  });
  return items.get(id);
 };
 element('settingsForm').elements=Object.fromEntries(
  ['screenSchedule','screenOff','screenOn','crop','orientation','order','videoSeconds','volume','autoUpdate','remoteEnabled'].map(key=>[key,element(key)]));
 const fields={mode:{},frequency:{},intensity:{},season:[1,2,8,4].map(value=>({value:String(value)}))};
 element('seasonalForm').elements=fields;
 element('seasonalPreviewChoice').value='filipa-de-vilhena';
 element('seasonalPreviewChoice').selectedOptions=[{textContent:'D. Filipa de Vilhena'}];
 let sent;
 const context={
  AbortController,document:{getElementById:element,querySelectorAll:()=>[]},setTimeout,clearTimeout,
  FormData:class{
   get(key){return {mode:'2',frequency:'0',intensity:'2'}[key];}
   getAll(){return ['1','8'];}
  },
  fetch:async(path,options)=>{
   if(path==='/api/session')return {ok:true,json:async()=>({csrf:'local-test',firstAccess:false})};
   if(path==='/api/state')return {ok:true,json:async()=>({seasonal:settings})};
   assert.equal(path,'/api/seasonal');
   assert.equal(options.headers['X-CSRF-Token'],'local-test');
   sent=JSON.parse(options.body);
   return {ok:true,json:async()=>sent};
  }
 };
 vm.createContext(context);
 const script=fs.readFileSync(require('node:path').join(__dirname,'../assets/app.js'),'utf8');
 await vm.runInContext(script,context);
 assert.deepEqual(fields.season.map(choice=>choice.checked),[true,true,true,true]);
 assert.equal(element('seasonalPreview').src,undefined);
 await element('seasonalForm').events.submit({preventDefault(){},currentTarget:element('seasonalForm')});
 assert.deepEqual(sent,{mode:2,enabled:9,frequency:0,intensity:2});
 assert.deepEqual(fields.season.map(choice=>choice.checked),[true,false,true,false]);
 element('seasonalPlay').events.click();
 assert.equal(element('seasonalPreview').src,'/seasonal-preview/filipa-de-vilhena.gif');
 assert.equal(element('seasonalPreview').hidden,false);
 element('seasonalStop').events.click();
 assert.equal(element('seasonalPreview').src,undefined);
 assert.equal(element('seasonalPreview').hidden,true);
});
