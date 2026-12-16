const net = require('node:net');
const os = require('node:os');
const fs = require('node:fs');
const validPort = value => /^\d{1,5}$/.test(String(value)) && Number(value) >= 1 && Number(value) <= 65535;
function localAddresses() {
 const result = new Set(['127.0.0.1', '::1']);
 // Android may restrict interface inspection. In that case do not trust LAN advertisements.
 try {
  for (const entries of Object.values(os.networkInterfaces())) {
   for (const entry of (entries || [])) result.add(entry.address.split('%')[0].toLowerCase());
  }
 } catch (_) {}
 return result;
}
function mdnsPorts(raw, addresses = localAddresses()) {
 const ports = new Set();
 for (const line of String(raw).split(/\r?\n/)) {
  const fields = line.trim().split(/\s+/);
  if (fields.length !== 3 || !/^_adb-tls-connect\._tcp\.?$/.test(fields[1])) continue;
  const match = fields[2].match(/^(?:\[([^\]]+)\]|([^:]+)):(\d{1,5})$/);
  if (!match || !validPort(match[3])) continue;
  const host = (match[1] || match[2]).split('%')[0].toLowerCase();
  if (addresses.has(host)) ports.add(Number(match[3]));
 }
 return [...ports];
}
const body=Buffer.from('host::\0');
const header=Buffer.alloc(24);
const cmd=0x4e584e43;
header.writeUInt32LE(cmd,0);
header.writeUInt32LE(0x01000000,4);
header.writeUInt32LE(4096,8);
header.writeUInt32LE(body.length,12);
header.writeUInt32LE(body.reduce((a,b)=>a+b,0),16);
header.writeUInt32LE((~cmd)>>>0,20);
const packet=Buffer.concat([header,body]);
function isTlsResponse(data) {
 if (data.length < 24) return false;
 const c=data.readUInt32LE(0);
 return c===0x534c5453 && data.readUInt32LE(20)===((~c)>>>0);
}
function probe(port) {return new Promise(resolve=>{
 const s=net.createConnection({host:'127.0.0.1',port});
 let done=false, data=Buffer.alloc(0);
 function end(ok){if(done)return;done=true;s.destroy();resolve(ok?port:0);}
 // Hard deadline, even if a service keeps sending tiny fragments.
 const deadline=setTimeout(()=>end(false),250);
 s.on('connect',()=>s.write(packet));
 s.on('data',chunk=>{
  data=Buffer.concat([data,chunk.subarray(0,24-data.length)]);
  if(data.length>=24)end(isTlsResponse(data));
 });
 s.on('error',()=>end(false));s.on('close',()=>{clearTimeout(deadline);end(false);});
});}
async function scan(){
 const deadline=Date.now()+18000;
 for(const [start,end] of [[32768,60999],[30000,32767],[61000,65535]]){
  for(let i=start;i<=end&&Date.now()<deadline;i+=128){
   const results=await Promise.all(Array.from({length:Math.min(128,end-i+1)},(_,j)=>probe(i+j)));
   const match=results.find(Boolean);if(match){console.log(match);return;}
  }
  if(Date.now()>=deadline) break;
 }
 process.exitCode=1;
}
if(require.main===module){
 if(process.argv[2]==='--mdns'){
  for(const port of mdnsPorts(fs.readFileSync(0,'utf8'))) console.log(port);
 } else if(process.argv[2]==='--scan'||process.argv.length===2){
  scan().catch(()=>{process.exitCode=1;});
 } else process.exitCode=2;
}
module.exports={validPort,mdnsPorts,isTlsResponse};
