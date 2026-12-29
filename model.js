const fs=require('fs'),z=require('zlib'),path=require('path')
function save(p,d){p='res/'+p;fs.mkdirSync(path.dirname(p),{recursive:true});fs.writeFileSync(p,typeof d==='string'||Buffer.isBuffer(d)?d:JSON.stringify(d,null,2))}
save('pack.mcmeta',{pack:{pack_format:15,description:'Kongowood | 1.20.1'}})
save('META-INF/mods.toml',`modLoader="javafml"
loaderVersion="[47,48)"
license="All Rights Reserved"
[[mods]]
modId="sblegends"
version="1.1.5"
logoFile="logo.png"
displayName="拔刀剑传说 · 金刚木"
description="""The final tempering of Sagequoia."""
`+[['forge','[47.4.32,48)'],['minecraft','[1.20.1]'],['slashblade','[1.9.67]'],['last_smith','[1.1.9-1.20.1]']].map(([m,v])=>'[[dependencies.sblegends]]\nmodId="'+m+'"\nmandatory=true\nversionRange="'+v+'"\nordering="AFTER"\nside="BOTH"\n').join(''))
const id='sblegends:kongowood',sa='sblegends:thousand_forgings',model='sblegends:model/kongowood'
save('data/sblegends/slashblade/named_blades/kongowood.json',{name:id,creativeGroup:'last_smith:slashblade',enchantments:[['sharpness',7],['smite',10],['bane_of_arthropods',8],['unbreaking',12],['power',5]].map(([id,lvl])=>({id:'minecraft:'+id,lvl})),properties:{attack_base:48,max_damage:2031,slash_art:sa,sword_type:['bewitched']},render:{carry_type:'katana',model:model+'.obj',texture:model+'.png',summon_sword_color:0xf3b94e}})
save('data/sblegends/recipes/kongowood.json',{type:'sblegends:kongowood_shaped',blade:id,category:'equipment',pattern:['DND','SBS','ANA'],key:{D:{item:'minecraft:diamond_block'},N:{item:'minecraft:netherite_ingot'},A:{item:'minecraft:ancient_debris'},S:{item:'slashblade:proudsoul_trapezohedron'},B:{item:'slashblade:slashblade',type:'slashblade:blade',request:{name:'last_smith:sagequoia',kill:5000,proud_soul:50000,refine:50}}},result:{item:'slashblade:slashblade'},show_notification:true})
save('data/sblegends/advancements/kongowood.json',{parent:'last_smith:sagequoia',criteria:{has_blade:{conditions:{items:[{type:'slashblade:slashblade',requestBlade:{name:id}}]},trigger:'minecraft:inventory_changed'}},display:{announce_to_chat:true,description:{translate:'advancement.sblegends.kongowood.desc'},frame:'challenge',hidden:false,icon:{item:'slashblade:slashblade',nbt:'{Enchantments:[{id:"minecraft:sharpness",lvl:7s},{id:"minecraft:smite",lvl:10s},{id:"minecraft:bane_of_arthropods",lvl:8s},{id:"minecraft:unbreaking",lvl:12s},{id:"minecraft:power",lvl:5s}],bladeState:{AttackAmplifier:0.0f,ComboRoot:"slashblade:standby",Damage:0,ModelName:"sblegends:model/kongowood.obj",RepairCounter:0,SpecialAttackType:"sblegends:thousand_forgings",StandbyRenderType:4b,SummonedSwordColor:15972686,SummonedSwordColorInverse:0b,TargetEntity:0,TextureName:"sblegends:model/kongowood.png",_onClick:0b,adjustXYZ:[0.0d,0.0d,0.0d],baseAttackModifier:48.0f,currentCombo:"slashblade:none",fallDecreaseRate:0.0f,isBroken:0b,isDefaultBewitched:1b,isSealed:0b,killCount:0,lastActionTime:0L,maxDamage:2031,proudSoul:0,translationKey:"item.sblegends.kongowood"}}'},show_toast:true,title:{color:'gold',translate:'advancement.sblegends.kongowood.title'}},requirements:[['has_blade']],sends_telemetry_event:true})
for(let [lang,name,title,desc,advTitle,advDesc] of [['zh_cn','名刀「金刚木」','千锤百炼','三锤定势，第四击破阵。前三斩抑制击退，末斩重击震退。主手抗性提升 IV，起锤后提升至 V，持续 2.5 秒。','千锤百炼','以将军木为基，经千锤百炼，铸就金刚木。'],['en_us','Kongowood','A Thousand Forgings','Three binding cuts followed by a crushing fourth strike. Main hand: Resistance IV, rising to V for 2.5 s on the first strike.','A Thousand Forgings','Forged from Sagequoia through a thousand temperings, Kongowood is born.']]){
save('assets/sblegends/lang/'+lang+'.json',{'item.sblegends.kongowood':name,'slash_art.sblegends.thousand_forgings':title,'slash_art.sblegends.thousand_forgings.desc':desc,'advancement.sblegends.kongowood.title':advTitle,'advancement.sblegends.kongowood.desc':advDesc,'enchantment.level.11':'XI','enchantment.level.12':'XII'})}
const colors=['753407','a45206','b36507','cf7808','e29813','f5b52c','ffdc73','fff1ae','771714','ad2417','dc391c','f36731','622513','bd4f26','222023','79552f'].map(h=>Buffer.from(h,'hex'))
function png(w,h,buf){
 const u=n=>{let b=Buffer.alloc(4);b.writeUInt32BE(n>>>0);return b}
 function chunk(t,d){let b=Buffer.concat([Buffer.from(t),d]),c=-1;for(let x of b){c^=x;for(let k=0;k<8;k++)c=(c>>>1)^((c&1)?0xedb88320:0)}return Buffer.concat([u(d.length),b,u(~c)])}
 return Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([u(w),u(h),Buffer.from([8,buf.length===h*(w*4+1)?6:2,0,0,0])])),chunk('IDAT',z.deflateSync(buf)),chunk('IEND',Buffer.alloc(0))])
}
let buf=Buffer.alloc(256*769)
for(let y=0;y<256;y++)for(let x=0;x<256;x++){
 let u=x%64,v=y%64,c=colors[(y>>6)*4+(x>>6)]
 let grain=Math.sin(v*1.65+1.6*Math.sin(u*.085+v*.09))+0.42*Math.cos(v*3.1+u*.08)
 for(let k=0;k<3;k++)buf[y*769+1+x*3+k]=Math.min(255,Math.round(c[k]*(1+grain*.105)))
}
save('assets/sblegends/model/kongowood.png',png(256,256,buf))
let isSheath=false;let uv=[],v=[],faces=[],grp,transform=p=>p,triangles=[]
function group(n,tr=p=>p){grp=n;faces.push('g '+n);transform=tr}
function tri(a,b,c,m){
 if(grp.startsWith("item_")&&!isSheath)[b,c]=[c,b];let i=v.length;let points=[a,b,c].map(transform);let tex=[a,b,c].map(([x,y,z])=>[(m%4+.07+.86*(42-x)/340)/4,((m>>2)+.5+.045*(y-(x<-35?Y(x):3))+.012*z)/4]);uv.push(...tex);triangles.push([grp,points,m,tex]);v.push(...points);faces.push('f '+[1,2,3].map(j=>(i+j)+'/'+(i+j)).join(' '))
}
function solid(rings,palette){
 let prev
 for(let [x,y,h,w]of rings){
 let r=[[0,w],[.65,.8*w],[1,0],[.65,-.8*w],[0,-w],[-.65,-.8*w],[-1,0],[-.65,.8*w]].map(([a,b])=>[x,y+a*h,b])
 for(let j=0;j<8;j++){let k=(j+1)%8,m=palette[j%palette.length]
 if(prev){tri(prev[j],prev[k],r[j],m);tri(r[j],prev[k],r[k],m)}
 else tri([x,y,0],r[k],r[j],m)
 }prev=r}
 let [x,y]=rings.at(-1);for(let j=0;j<8;j++)tri([x,y,0],prev[j],prev[(j+1)%8],palette[0])
}
const Y=x=>3-30*((x+35)/256)**2
function band(x,l,h,w,m){solid([[x,3,h,w],[x-l,3,h,w]],m)}
function diamond(x,y,z,l,h,mat){
 for(const side of [-1,1]){
 let a=[x+l,y,z*side],b=[x,y+h,z*side],c=[x-l,y,z*side],d=[x,y-h,z*side];
 if(side>0){tri(a,b,c,mat);tri(a,c,d,mat)}else{tri(c,b,a,mat);tri(d,c,a,mat)}
 }}
function blade(broken=false,fragment=false){
 if(!fragment){
 band(42,74,6.1,4.1,[4,5,4,3,4,3,2,3])
 // Continuous lacquered cord, wound round the original wooden grip.
 const strand=(x,a,r)=>[x,3+6.75*Math.cos(a)*r,4.75*Math.sin(a)*r]
 const step=2; for(let j=0;j<144;j+=step){
   const section=(i,k)=>strand(32-i*60/144+k*1.47,i*Math.PI/8,[.992,1.045,1.08,1.05,.992][k])
   for(let k=0;k<4;k++){
     const a=section(j,k),b=section(j,k+1),c=section(j+step,k),d=section(j+step,k+1)
     let m=[8,10,11,9][k]
     tri(a,c,b,m);tri(b,c,d,m)
   }
 }
 band(42,3,6.3,4.3,[4,6,5,3]);band(-28,5,6.4,4.5,[5,6,4,3])
 band(-33,4,7,5,[4,6,4,3]);band(-37,4,5.9,2.4,[4,5,4,3])
 }
 if(!fragment)for(let x of [-48,-55,-62])diamond(x,Y(x),1.55,2.6,1.55,6); let xs=[-36,-52,-73,-95,-112,-132,-153,-174,-195,-216,-237,-258,-273,-284,-292].filter(x=>fragment?x<=-112:!broken||x>=-112)
 solid(xs.map(x=>[x,Y(x),x==-292?.28:x==-284?2.9:6.1+(x+36)*.005,x==-292?.1:1.32]),[3,6,6,3,2,1,1,2])
 for(let side of [1,-1])for(let j=1;j<xs.length;j++){
 let a=xs[j-1],b=xs[j];if(b<-273)continue
 const p=(x,t)=>[x,Y(x)+t,side*1.39];let l=Math.sin(j*2)*.68,h=Math.sin((j+1)*2)*.68
 tri(p(a,l),p(b,h),p(a,l+.55),5);tri(p(a,l+.55),p(b,h),p(b,h+.55),5)
 }
}
function sheath(){solid(Array.from({length:15},(_,i)=>{let x=-37-i*18.5;return [x,Y(x),6.6,4.2]}),[4,5,4,3,4,3,2,3])
 for(let x of [-37,-288])solid([[x,Y(x),7,4.6],[x-5,Y(x-5),7,4.6]],[4,6,4,3])
 for(let x of [-55,-65,-75]){diamond(x,Y(x),4.4,4.5,2.8,5);diamond(x,Y(x),4.5,2.4,1.4,2)}
}
group('blade');blade();group('sheath');sheath();group('blade_damaged');blade(true);group('blade_fragment');blade(false,true)
// Inventory only. Native durability diamond remains visible outside the inlay.
function face2(points,m,z){
 const pp=points.map(([x,y])=>[x,y,z])
 for(let j=1;j<pp.length-1;j++){
 let a=[pp[0],pp[j],pp[j+1]],i=v.length
 let tex=a.map(([x,y])=>[(m%4+.5+x/125)/4,((m>>2)+.5-y/125)/4])
 triangles.push([grp,a,m,tex]);v.push(...a);uv.push(...tex)
 faces.push('f '+[1,2,3].map(k=>(i+k)+'/'+(i+k)).join(' '))
 }
}
function crest(){
 for(let [r,m,z] of [[53,0,5.2],[50.5,5,5.5],[48,0,5.8]])
 face2([[0,r],[-r,0],[0,-r],[r,0]],m,z)
 // Tapered brush paths, with a rising baseline.
 const lines=[
 [[-1,38,1],[3,36,5],[-3,27,4],[-11,21,3],[-20,16,.25]],
 [[1,33,2],[10,26,3.7],[16,24,4.5],[20,24,.3]],
 [[-8,23,.6],[-5,22,3],[6,24,3.4],[9,23,.3]],
 [[-13,16,.4],[-10,15,3.5],[10,18,3.1],[13,17,.3]],
 [[-2,22,2],[1,20,4.6],[-1,4,2.3]],
 [[-11,13,.4],[-6,10,3.8],[-6,7,.5]],
 [[10,15,1],[9,12,4.4],[4,8,.3]],
 [[-16,4,.4],[-13,3,4],[-1,5,3],[13,6,4],[17,4,.3]]]
  for(const original of lines){
 let path=original
 for(let pass=0;pass<2;pass++){
 let sm=[path[0]]
 for(let i=1;i<path.length;i++)for(let t of [.2,.8])sm.push(path[i-1].map((a,j)=>a*(1-t)+path[i][j]*t))
 path=sm.concat([path.at(-1)])
 }
 let a,b
 for(let i=0;i<path.length;i++){
 let [x,y,w]=path[i],p=path[Math.max(i-1,0)],q=path[Math.min(i+1,path.length-1)]
 let dx=q[0]-p[0],dy=q[1]-p[1],k=w/(2*Math.hypot(dx,dy))
 let c=[x+dy*k,y-dx*k],d=[x-dy*k,y+dx*k]
 if(i)face2([a,c,d,b],7,6.35)
 a=c;b=d
 }}
}
for(let n of ['item_blade','item_damaged','item_bladens']){
 function icon(x,y,z,scabbard){
 let t=scabbard?(-37-x)/259:(42-x)/334
 if(!scabbard)t=t<.235?t*1.24:.2914+(t-.235)*.7086/.765; let offset=(y-(x<-35?Y(x):3))*.695
 let bend=4*t*(1-t)


 // Bow both toward the bottom, with symmetrical endpoints.
 let ext=scabbard?0:Math.max(0,1-t/.29);return [(scabbard?-1:1)*(-49+98*t-9*bend+offset-4*ext),49-98*t-9*bend+offset+8*ext,(scabbard?13:22)+z*.55]
 }
 group(n,([x,y,z])=>icon(x,y,z,false));crest();blade(n=='item_damaged')
 if(n!='item_bladens'){isSheath=true;transform=([x,y,z])=>icon(x,y,z,true);sheath();isSheath=false}
}

const f=x=>x.toFixed(6)
let obj=v.map(p=>'v '+p.map(f).join(' '));for(let [u,w] of uv)obj.push('vt '+f(u)+' '+f(1-w))
save('assets/sblegends/model/kongowood.obj',obj.concat(faces).join('\n')+'\n')
console.log(v.length/3,'triangles')
fs.mkdirSync('build',{recursive:true});fs.writeFileSync('build/render.json',JSON.stringify(triangles))





function logo(w){
const t=triangles,h=w,stride=w*4+1,pixels=Buffer.alloc(stride*h),depth=new Float32Array(w*h).fill(-999)
for(let [g,p,m,uv] of t){
 if(g!='item_blade')continue
 let s=w/134
 let [a,b,c]=p.map(([x,y,z])=>[w/2+x*s,h/2+4*s-y*s,z])
 let [u,v]=[b[0]-a[0],b[1]-a[1]],[r,q]=[c[0]-a[0],c[1]-a[1]],d=u*q-v*r;if(!d)continue
 for(let y=Math.floor(Math.min(a[1],b[1],c[1]));y<=Math.max(a[1],b[1],c[1]);y++)for(let x=Math.floor(Math.min(a[0],b[0],c[0]));x<=Math.max(a[0],b[0],c[0]);x++){
 let i=((x-a[0])*q-(y-a[1])*r)/d,j=((y-a[1])*u-(x-a[0])*v)/d;if(i<0||j<0||i+j>1)continue
 let k=y*w+x,z=a[2]*(1-i-j)+b[2]*i+c[2]*j;if(depth[k]>z)continue;depth[k]=z;pixels[y*stride+4+x*4]=255
 let [tx,ty]=[0,1].map(n=>Math.floor(256*(uv[0][n]*(1-i-j)+uv[1][n]*i+uv[2][n]*j))%64);let grain=Math.sin(ty*1.65+1.6*Math.sin(tx*.085+ty*.09))+0.42*Math.cos(ty*3.1+tx*.08);for(let ch=0;ch<3;ch++)pixels[y*stride+1+x*4+ch]=Math.min(255,Math.round(colors[m][ch]*(1+grain*.105)))
 }}
return png(w,h,pixels)
}
save('logo.png',logo(256));fs.writeFileSync('Kongowood-1.1.5-logo.png',logo(512))






