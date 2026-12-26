import sys

from PIL import Image,ImageDraw,ImageFilter
import numpy as np,random,math
W,H=1920,1080
y,x=np.ogrid[:H,:W]
for i,(base,sky,glow,orb) in enumerate([
([6,12,41],[41,95,212],[232,125,176],[255,235,222]),
([13,8,42],[91,53,182],[246,98,110],[255,225,151]),
([3,20,32],[4,117,133],[90,240,153],[201,255,213])]):
 r=random.Random(i+34)
 X,Y,R=1400,422,228
 d=np.hypot(x-X,y-Y)
 def ch(k):
  a=base[k]+(sky[k]-base[k])*(y/710)**1.5+glow[k]*np.exp(-d/370)*.74
  b=orb[k]*(1-.22*(y-Y+R)/(2*R)) + 10*np.sin(y/19+x/62)*i
  return np.where(d<R,b,a)
 a=np.stack([ch(k) for k in range(3)],2)
 im=Image.fromarray(np.uint8(a.clip(0,255)));p=ImageDraw.Draw(im,'RGBA')
 for _ in range(950):
  u,v=r.randrange(W),r.randrange(640)
  if math.hypot(u-X,v-Y)>R:
   s=r.choice([0,1,1,2]);p.ellipse((u,v,u+s,v+s),(230,249,255,r.randint(60,230)))
 for j in range(4):
  u,v=r.randint(650,1850),r.randint(30,315)
  for k in range(120):p.line((u+k,v-k*.4,u+k+1,v-k*.4),(242,254,255,int(180-k*1.5)),2)
 if i==1:
  for t in [0,8,24,35,37,41,46,61]:
   pts=[]
   for j in range(420):
    q=.0075*j;u=(455+t)*math.cos(q);v=(78+t*.18)*math.sin(q)
    pts.append((X+u*.95+v*.32,Y-u*.32+v*.95))
   p.line(pts,(255,217,192,164),3)
 for j in range(6):
  col=tuple(int(base[k]*.55+sky[k]*(.78-j*.14)+glow[k]*(.24-j*.046)) for k in range(3))
  ridge=[]
  for u in range(W):
   if u%160==0: pass
   ridge.append(560+j*74+85*math.sin(u/182+j*1.93)+44*math.sin(u/71+j)+16*math.sin(u/26+j*3)+7*math.sin(u/7)+r.random()*5)
  p.polygon([(0,H)]+list(enumerate(ridge))+[(W,H)],col)
  if j>=3:
   for u in range(0,W,4):
    v=ridge[u]+7;h=r.randint(7,20)*(j-2)*(2 if i==2 else 1)
    for t in range(3):
     w=h*(.08+t*.031); b=v-h*.24*t
     p.polygon([(u-w,b),(u,b-h*.59),(u+w,b)],col)
 for j in range(9):
  u,v=r.randint(1030,1340),r.randint(320,523);w=r.randrange(6,20)
  p.line([(u-w,v-w*.4),(u,v),(u+w,v-w*.55)],(15,31,56,215),3)
 a=np.asarray(im)+np.random.default_rng(3).normal(0,1.8,(H,W,1))
 Image.fromarray(np.uint8(a.clip(0,255))).save(''+str(i)+'.jpg',quality=93)
im=Image.new('RGB',(256,256),'#0b1837'); p=ImageDraw.Draw(im)
p.ellipse((57,57,199,199),'#67cfff');p.arc((12,92,244,164),0,360,'white',9)
im.rotate(30).save('mark.png')
