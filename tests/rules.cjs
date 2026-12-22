const {initializeTestEnvironment,assertSucceeds:yes,assertFails:no}=require('@firebase/rules-unit-testing');
(async()=>{
const env=await initializeTestEnvironment({projectId:'demo-native',database:{host:'127.0.0.1',port:9000,rules:require('fs').readFileSync('database.rules.json','utf8')}});
try{
await env.clearDatabase();
const a=env.authenticatedContext('a',{email:'a@example.com'}).database(),b=env.authenticatedContext('b').database(),anon=env.unauthenticatedContext().database();
const profile={Name:'A',Phone:'0777777777',Email:'a@example.com'};
await yes(a.ref('User/a').set(profile));
await no(a.ref('User/a').set({...profile,Password:'forbidden'}));
await no(b.ref('User/a').once('value'));
await no(anon.ref('FoodItems').once('value'));
await yes(a.ref('FoodItems').once('value'));
const value={userId:'a',created:1,date:'today',subtotal:4000,tax:80,delivery:10,total:4090,items:{item0:{title:'Wedding Cake',price:4000,quantity:1}}};
await no(b.ref('Orders/one').set(value));
await no(a.ref('Orders/one').set({...value,total:1}));
await yes(a.ref('Orders/one').set(value));
await no(a.ref('Orders/one').set(value));
await no(a.ref('Orders').once('value'));
await no(b.ref('Orders').orderByChild('userId').equalTo('a').once('value'));
await yes(a.ref('Orders').orderByChild('userId').equalTo('a').once('value'));
await no(b.ref('Orders/one').once('value'));
await yes(a.ref('Feedback/one').set({userId:'a',Name:'A',Comment:'great'}));
await no(b.ref('Rating/one').set({userId:'b',RatedValue:4}));
await no(a.ref('Rating/one').set({userId:'a',RatedValue:7}));
await yes(a.ref('Rating/one').set({userId:'a',RatedValue:4}));
console.log('17 checks passed');
}finally{await env.cleanup();}
})().catch(e=>{console.error(e);process.exitCode=1;});
