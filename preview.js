const fs=require('fs'),z=require('zlib'),path=require('path')
const src=fs.readFileSync('model.js','utf8');eval(src.slice(src.indexOf('const colors='),src.indexOf('let buf='))+`
const t=JSON.parse(fs.readFileSync('build/render.json'))
const w=1200,h=440,stride=w*3+1,buf=Buffer.alloc(stride*h),depth=new Float32Array(w*h).fill(-999)
for(let y=0;y<h;y++)for(let x=0;x<w;x++){let off=y*stride+x*3+1;[30,36,38].forEach((v,i)=>buf[off+i]=v+(x>815?9:0))}
for(let [g,p,m,uv] of t){
 if(!['blade','sheath','item_blade'].includes(g))continue
 let gui=g=='item_blade',s=gui?1.75:2.18
 let [a,b,c]=p.map(([x,y,z])=>[(gui?1010:138)+(gui?x:-x)*s,(gui?234:g=='blade'?120:265)-y*s,z])
 let [u,v]=[b[0]-a[0],b[1]-a[1]],[r,q]=[c[0]-a[0],c[1]-a[1]],d=u*q-v*r;if(!d)continue
 for(let y=Math.floor(Math.min(a[1],b[1],c[1]));y<=Math.max(a[1],b[1],c[1]);y++)for(let x=Math.floor(Math.min(a[0],b[0],c[0]));x<=Math.max(a[0],b[0],c[0]);x++){
 let i=((x-a[0])*q-(y-a[1])*r)/d,j=((y-a[1])*u-(x-a[0])*v)/d;if(i<0||j<0||i+j>1)continue
 let k=y*w+x,z=a[2]*(1-i-j)+b[2]*i+c[2]*j;if(depth[k]>z)continue;depth[k]=z
 let [tx,ty]=[0,1].map(n=>Math.floor(256*(uv[0][n]*(1-i-j)+uv[1][n]*i+uv[2][n]*j))%64);let grain=Math.sin(ty*1.65+1.6*Math.sin(tx*.085+ty*.09))+0.42*Math.cos(ty*3.1+tx*.08);for(let ch=0;ch<3;ch++)buf[y*stride+1+x*3+ch]=Math.min(255,Math.round(colors[m][ch]*(1+grain*.105)))
 }}
fs.writeFileSync('Kongowood-1.1.5-preview.png',png(w,h,buf))
`)




