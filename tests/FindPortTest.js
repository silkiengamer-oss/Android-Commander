const assert = require('node:assert/strict');
const {mdnsPorts,validPort,isTlsResponse} = require('../assets/find-port.js');
const local = new Set(['127.0.0.1','192.168.1.20','fe80::ab']);
const listing = [
 'List of discovered mdns services',
 'pair _adb-tls-pairing._tcp 192.168.1.20:12345',
 'legacy _adb._tcp 192.168.1.20:5555',
 'other _adb-tls-connect._tcp 192.168.1.21:30222',
 'our-device _adb-tls-connect._tcp 192.168.1.20:42424',
 'duplicate _adb-tls-connect._tcp. 127.0.0.1:42424',
 'loopback _adb-tls-connect._tcp 127.0.0.1:43434',
 'ipv6 _adb-tls-connect._tcp [fe80::ab%wlan0]:44444',
 'invalid _adb-tls-connect._tcp 127.0.0.1:65536',
 'bad _adb-tls-connect._tcp 127.0.0.1:0',
 'hostname _adb-tls-connect._tcp localhost:34567',
 'extra _adb-tls-connect._tcp 127.0.0.1:45678 extra'
].join('\r\n');
assert.deepEqual(mdnsPorts(listing,local),[42424,43434,44444]);
assert.deepEqual(mdnsPorts(listing,new Set(['127.0.0.1'])),[42424,43434]);
assert.deepEqual(mdnsPorts('',local),[]);
for(const port of [1,65535,'00420']) assert.equal(validPort(port),true);
for(const port of [0,65536,-1,'abc','123456','1.5','']) assert.equal(validPort(port),false);
const packet=Buffer.alloc(24);packet.writeUInt32LE(0x534c5453,0);packet.writeUInt32LE((~0x534c5453)>>>0,20);
assert.equal(isTlsResponse(packet),true);
assert.equal(isTlsResponse(packet.subarray(0,23)),false);
packet.writeUInt32LE(0,20);assert.equal(isTlsResponse(packet),false);
console.log('FIND_PORT_TESTS_OK');
