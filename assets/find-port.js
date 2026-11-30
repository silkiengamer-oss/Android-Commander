const net = require('node:net');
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
function probe(port){return new Promise(resolve=>{
 let s=net.createConnection({host:'127.0.0.1',port}), done=false, data=Buffer.alloc(0);
 function end(ok){if(done)return;done=true;s.destroy();resolve(ok?port:0);}
 s.setTimeout(250);
 s.on('connect',()=>s.write(packet));
 s.on('data',chunk=>{data=Buffer.concat([data,chunk]);if(data.length>=24){const c=data.readUInt32LE(0);end(c===0x534c5453 && data.readUInt32LE(20)===((~c)>>>0));}});
 s.on('error',()=>end(false));s.on('timeout',()=>end(false));s.on('close',()=>end(false));
});}
(async()=>{
 const ranges=[[32768,60999],[30000,32767],[61000,65535]];
 for(const [start,end] of ranges){
   for(let i=start;i<=end;i+=128){
      const results=await Promise.all(Array.from({length:Math.min(128,end-i+1)},(_,j)=>probe(i+j)));
      const match=results.find(Boolean);if(match){console.log(match);return;}
   }
 }
 process.exitCode=1;
})().catch(()=>{process.exitCode=1;});
