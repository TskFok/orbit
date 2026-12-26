package local.orbit.deck;
import android.app.*;
import android.os.*;
import android.view.*;
import android.content.*;
import android.graphics.*;
import android.widget.Toast;
import java.io.*;
import java.util.*;
public class Deck extends Activity {
 Board board;
 public void onCreate(Bundle b){super.onCreate(b);board=new Board();board.init3();setContentView(board);}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 public void onBackPressed(){if(board.page!=0){board.open(0);}else if(!isTaskRoot()||getIntent().hasCategory(Intent.CATEGORY_LAUNCHER))moveTaskToBack(true);}
 protected void onNewIntent(Intent it){super.onNewIntent(it);setIntent(it);board.open(0);}
 protected void onActivityResult(int req,int res,Intent it){super.onActivityResult(req,res,it);if(req==88&&res==RESULT_OK&&it!=null&&it.getData()!=null)board.importPhoto(it.getData());}
 protected void onResume(){super.onResume();if(board!=null){board.complete();board.appsReady=false;if(board.page==1||board.page==2){board.scan();board.refreshList();}board.statusAt=0;board.invalidate();}}
 class Board extends View {
 String[] pkg={"psplay.grill.com","com.limelight","com.studio08.xbgamestream","com.k2.consolelauncher","com.levelinfinite.southpole.gamepad.launcher"};
 String[] names={"PXPlay","Moonlight","XBPlay"}, system={"PLAYSTATION","PC","XBOX"}, details={"PlayStation  4  /  5","PC  ·  Sunshine","Xbox  One  /  Series X|S"};
 String[] menu={"Console Launcher","原厂掌机模式","默认桌面设置","Android 设置"};
 Bitmap[] pics=new Bitmap[3],tiles=new Bitmap[3]; Paint p=new Paint(7); Canvas c;
 int sel=getPreferences(0).getInt("platform",0),old=sel,row=0,battery;
 boolean stick=false;long start;float downX;int white=0xfffafcff,dim=0xffc2cde1;
 int[] accents={0xff8bdcff,0xffffbd8c,0xff8dffce};
 Board(){super(Deck.this);setFocusableInTouchMode(true);requestFocus();
 for(int i=0;i<3;i++)try(InputStream in=getAssets().open(i+".jpg")){BitmapFactory.Options opt=new BitmapFactory.Options(); opt.inMutable=true;
 pics[i]=BitmapFactory.decodeStream(in,null,opt);
 tiles[i]=Bitmap.createBitmap(264,164,Bitmap.Config.ARGB_8888);
 c=new Canvas(tiles[i]);c.drawBitmap(pics[i],new Rect(590,0,1910,820),new Rect(0,0,264,164),p);
 c=new Canvas(pics[i]);fade(0,0,1380,0,0xef040b1d,0x00020916);fade(0,610,0,1050,0x00040a1a,0xf9070c19);c=null;
 pics[i].prepareToDraw();}catch(Exception e){throw new RuntimeException(e);}
 }
 void box(float x,float y,float w,float h,float r,int color,float stroke){
 p.setColor(color);p.setStyle(stroke>0?Paint.Style.STROKE:Paint.Style.FILL);p.setStrokeWidth(stroke);
 c.drawRoundRect(x,y,x+w,y+h,r,r,p);p.setStyle(Paint.Style.FILL);}
 void label(String s,float x,float y,float size,int color,boolean bold){
 p.setTypeface(Typeface.create("sans-serif",bold?1:0));p.setTextSize(size);p.setColor(color);c.drawText(s,x,y,p);}
 void fade(float x,float y,float X,float Y,int a,int b){p.setShader(new LinearGradient(x,y,X,Y,a,b,Shader.TileMode.CLAMP));p.setColor(white);c.drawRect(0,0,1920,1080,p);p.setShader(null);}
 boolean motion=getPreferences(0).getBoolean("motion",true);
 long statusAt; String time="",percent="";
 final java.text.SimpleDateFormat clock=new java.text.SimpleDateFormat("HH:mm",Locale.getDefault());
 final Path ribbon=new Path();
 final Shader[] waves=new Shader[3];
 Shader wave(){int tone=accents[sel];if(waves[sel]==null)waves[sel]=new LinearGradient(510,0,1580,0,new int[]{tone&0xffffff,tone,0xfff3fdff,tone},new float[]{0,.44f,.67f,1},Shader.TileMode.CLAMP);return waves[sel];}
 final Paint luminous=new Paint(3);
 final Shader mist=new RadialGradient(0,0,1,new int[]{0xffffffff,0x66ffffff,0x00ffffff},new float[]{0,.24f,1},Shader.TileMode.CLAMP);
 final Matrix mx=new Matrix();
 void light(float x,float y,float w,float h,int color,int alpha){
 mx.setScale(w,h);mx.postTranslate(x,y);mist.setLocalMatrix(mx);
 luminous.setShader(mist);luminous.setAlpha(alpha);
 c.drawRect(x-w,y-h,x+w,y+h,luminous);
 }
 void sky(float sec,int hue){
 float a=(float)Math.sin(sec*.45),b=(float)Math.cos(sec*.32);
 light(1430+30*a,410,450,400,hue,30);
 p.setStyle(Paint.Style.STROKE);
 p.setShader(wave());for(int i=0;i<15;i++){
 float f=i/14f;
 ribbon.rewind();ribbon.moveTo(510,874+f*16);
 ribbon.cubicTo(1080,850+78*a-110*f,1170+100*b,545+145*f+70*b,1570,720+36*a);
 ribbon.cubicTo(1760,790-60*f,1800,690+95*b-120*f,1970,440+200*f+65*a);
 p.setColor(i%5==0?white:hue);p.setAlpha(i==0?150:24+i%4*12);p.setStrokeWidth(i==0?2.5f:1.2f);
 c.drawPath(ribbon,p);}p.setShader(null);
 p.setStyle(Paint.Style.FILL);
 for(int i=0;i<110;i++){
 float speed=4+i%7;
 float u=(float)((i*673.77+sec*speed)%2020)-50+20*(float)Math.sin(sec*.4+i);
 float v=930-(float)((i*431.23+sec*(6+i%12))%890);
 float pulse=.5f+.5f*(float)Math.sin(sec*(.65+i%4*.18)+i*2.7);
 float radius=(1+i%4)*(.45f+pulse*.65f);
 if(u<800||v>918)continue;
 if(i%4==0)light(u,v,6*radius,6*radius,hue,(int)(100*pulse));
 p.setColor(i%3==0?hue:white);p.setAlpha((int)(35+pulse*165));c.drawCircle(u,v,radius,p);}
 float k=(sec%11f)/11f;
 if(k<.18f){
 float f=k/.18f,x=1770-740*f,y=100+300*f;
 p.setStrokeWidth(2);p.setColor(white);
 for(int j=0;j<26;j++){p.setAlpha((int)(200*Math.sin(f*Math.PI)*(26-j)/26));c.drawLine(x+6*j,y-2.43f*j,x+6*j+6,y-2.43f*j-2.43f,p);}
 light(x,y,14,14,hue,(int)(210*Math.sin(f*Math.PI)));}
 p.setColor(white);
 }
 void layer(int i,int alpha,float z,float dx,float dy){
 c.save();c.translate(dx,dy);c.scale(z,z,960,540);pic(i,alpha);c.restore();}
 void pic(int i,int alpha){p.setAlpha(alpha);c.drawBitmap(pics[i],null,new Rect(0,0,1920,1080),p);p.setAlpha(255);}
 protected void onDraw(Canvas canvas){
 c=canvas;c.save();c.scale(getWidth()/1920f,getHeight()/1080f);
 long now=SystemClock.uptimeMillis();
 float raw=motion?Math.min(1,(now-start)/480f):1;
 float t=raw*raw*(3-2*raw),remain=1-t;
 float sec=motion?(now%11000000)/1000f:2;
 int dir=(sel-old+3)%3==1?1:-1;
 if(hasWindowFocus()&&isShown() ){
 if(page!=0)postInvalidateDelayed(page==6?2000:5000);else if(raw<1)postInvalidateOnAnimation();else postInvalidateDelayed(motion?23:10000);}
 float dx=motion?18*(float)Math.sin(sec*.22):0,dy=motion?8*(float)Math.cos(sec*.23):0;
 if(theme==4&&userPic!=null){p.setColor(white);c.drawBitmap(userPic,0,0,p);fade(0,0,1220,0,0xc5040b1d,0x00020916);}else if(theme>0)layer(Math.min(2,theme-1),255,1.04f,dx,dy);else{if(raw<1)layer(old,255,1.04f+.055f*t,dx-dir*45*t,dy);
 layer(sel,(int)(255*t),1.04f+.12f*remain,dx+dir*65*remain,dy);}

 int accent=android.graphics.Color.rgb((int)(Color.red(accents[old])*remain+Color.red(accents[sel])*t),(int)(Color.green(accents[old])*remain+Color.green(accents[sel])*t),(int)(Color.blue(accents[old])*remain+Color.blue(accents[sel])*t));
 if(theme>=1&&theme<=3)accent=accents[theme-1];if(page==0)sky(sec,accent);else c.drawColor(0xad060d20);
  p.setColor(accent);c.drawCircle(127,91,22,p);c.save();c.rotate(-30,127,91);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(white);c.drawOval(88,80,166,102,p);c.restore();p.setStyle(Paint.Style.FILL);
 label("O R B I T",183,104,35,white,true);nav(accent);
 if(now>=statusAt){statusAt=now+(page==6?1900:4900);battery=((BatteryManager)getSystemService(BATTERY_SERVICE)).getIntProperty(4);
 time=clock.format(new Date());percent=battery+"%";if(page==3||page==6)stats();if(page==6)readSystem();}label(percent,1498,102,29,white,false);box(1589,78,47,24,5,white,2);box(1593,82,39*Math.max(0,battery)/100f,16,2,accent,0);box(1639,85,4,10,2,white,0);
 label(time,1705,104,36,white,true);
 if(page>0){if(page==3)dashboard();else if(page==4)history();else if(page==5)storePage();else if(page==6)monitor();else library();c.restore();return;}
 for(int i=0;i<3;i++){
 int x=100+i*292,y=208;boolean active=i==sel;
 float focus=tabFocus?0:active?t:(old==i?remain:0);
 c.save();float scale=.89f+.14f*focus;c.scale(scale,scale,x+132,y+82);
 if(focus>0){light(x+132,y+120,234,146,accent,(int)(120*focus));box(x-8,y-8,280,180,24,Color.argb((int)(255*focus),255,255,255),4);}
 
 c.save();Path path=new Path();path.addRoundRect(new RectF(x,y,x+264,y+164),18,18,Path.Direction.CW);c.clipPath(path);
 p.setColor(white);c.drawBitmap(tiles[i],x,y,p);
 fade(0,y+40,0,y+166,active?0:0x5500071c,0xe0040b19);
 label(system[i],x+20,y+139,24,white,true);c.restore();c.restore();}
 for(int i=0;i<3;i++)box(104+i*51,413,39,4,2,0x55ffffff,0);
 box(104+51*(old*remain+sel*t),412,39,6,3,accent,0);
 c.save();
 label("0"+(sel+1)+"    /    03",101,493,26,accent,true);
 if(raw<1)titles(old,remain,-dir*100*t);
 titles(sel,t,dir*100*remain);c.restore();
 light(254,796,245,92,accent,(int)(39+10*Math.sin(sec*1.75)));
 box(100,751,300,87,44,white,0);p.setColor(0xff12192b);Path play=new Path();play.moveTo(151,781);play.lineTo(151,808);play.lineTo(173,794);play.close();c.drawPath(play,p);label("启动应用",199,806,33,0xff12192b,true);
 box(100,929,1720,1,0,0x55ffffff,0);
 if(tabFocus)tabHint();else {label("L1 / R1  切换栏目    ← →  平台",100,1009,26,dim,false);
 label("↓    应用库",538,1009,27,white,true);label(motion?"X    动效开":"X    动效关",860,1009,27,dim,false);label("A    启动",1120,1009,27,white,true);label("Y    控制中心",1320,1009,27,white,true);label("B    返回",1680,1009,27,dim,false);
 }welcome(now);c.restore();}
 void titles(int i,float f,float d){
 int a=(int)(255*f)<<24;
 label(names[i],93+d,620,117,a|0xffffff,true);
 label(details[i],104+d*.7f,685,35,a|0xc2cde1,false);}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f){stick=false;statusAt=0;invalidate();}}
 void toggle(){motion=!motion;start=0;getPreferences(0).edit().putBoolean("motion",motion).apply();invalidate();}
 void shift(int step){choose((sel+step+3)%3);invalidate();}
 void choose(int i){if(i!=sel){old=sel;sel=i;start=SystemClock.uptimeMillis();getPreferences(0).edit().putInt("platform",i).apply();invalidate();}}
 void launch(){try{Intent it=getPackageManager().getLaunchIntentForPackage(pkg[sel]);
 if(it==null)throw new ActivityNotFoundException();via(it);invalidate();}catch(Exception e){Toast.makeText(Deck.this,"无法打开，请检查应用是否已安装",Toast.LENGTH_SHORT).show();}}
final SharedPreferences pref=getPreferences(0);
 int theme=pref.getInt("theme",0);
 Bitmap userPic;
 long hello;
 boolean welcomePending,welcoming;
 void dismissWelcome(){welcomePending=false;welcoming=false;}
 String folder="";
 boolean sound=pref.getBoolean("sound",true),rumble=pref.getBoolean("rumble",true);
 Vibrator motor;
 void init3(){
 int currentBoot=boot();
 if(pref.getInt("greetBoot",-2)!=currentBoot){
 welcomePending=pref.getBoolean("intro",true);
 pref.edit().putInt("greetBoot",currentBoot).apply();}
 motor=(Vibrator)getSystemService(VIBRATOR_SERVICE);
 if(motor==null||!motor.hasVibrator())for(int id:InputDevice.getDeviceIds()){
 InputDevice dev=InputDevice.getDevice(id);if(dev!=null&&dev.supportsSource(InputDevice.SOURCE_GAMEPAD)&&dev.getVibrator().hasVibrator()){motor=dev.getVibrator();break;}}
 if(new File(getFilesDir(),"photo.jpg").exists()){userPic=BitmapFactory.decodeFile(new File(getFilesDir(),"photo.jpg").getPath());if(userPic==null&&theme==4)theme=0;}
 }
 void feedback(boolean confirm){
 if(sound)audio.playSoundEffect(confirm?0:3);
 if(rumble&&motor!=null&&motor.hasVibrator())try{motor.vibrate(VibrationEffect.createOneShot(confirm?24:12,confirm?106:55));}catch(Exception ignored){}
 }
 void welcome(long now){
 if(welcomePending){hello=now;welcomePending=false;welcoming=true;}
 if(!welcoming)return;
 float t=(now-hello)/1600f;if(t>=1){welcoming=false;return;}
 int alpha=(int)(255*Math.min(1,(1-t)*3));
 c.drawColor(Color.argb(alpha,4,10,27));c.save();c.translate(960,492);
 c.rotate(-30+(1-t)*(1-t)*130);
 float r=75+38*(1-t)*(1-t);
 p.setColor(Color.argb(alpha,126,208,255));c.drawCircle(0,0,r,p);
 p.setColor(Color.argb(alpha,245,253,255));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);
 c.drawOval(-r*1.7f,-r*.48f,r*1.7f,r*.48f,p);p.setStyle(Paint.Style.FILL);
 c.rotate(t*350);c.drawCircle(r*1.7f,0,8,p);c.restore();
 p.setTextAlign(Paint.Align.CENTER);label("O R B I T",960,706,65,Color.argb(alpha,243,248,255),true);p.setTextAlign(Paint.Align.LEFT);postInvalidateOnAnimation();}
 void note(String msg){Toast.makeText(Deck.this,msg,Toast.LENGTH_SHORT).show();}
 void via(Intent it){
 ComponentName cn=it.getComponent();
 for(int i=0;i<3;i++)if(cn!=null&&pkg[i].equals(cn.getPackageName())){
 pref.edit().putInt("pending",i).putLong("begin",SystemClock.uptimeMillis()).putLong("epoch",System.currentTimeMillis()).putInt("boot",boot()).commit();}
 try{startActivity(it);}catch(RuntimeException err){pref.edit().remove("pending").apply();throw err;}}
 int boot(){return android.provider.Settings.Global.getInt(getContentResolver(),"boot_count",-1);}
 boolean access(){return ((AppOpsManager)getSystemService(APP_OPS_SERVICE)).unsafeCheckOpNoThrow("android:get_usage_stats",android.os.Process.myUid(),getPackageName())==AppOpsManager.MODE_ALLOWED;}
 long foreground(int i,long from,long end){
 android.app.usage.UsageEvents events=((android.app.usage.UsageStatsManager)getSystemService(USAGE_STATS_SERVICE)).queryEvents(from,end);
 android.app.usage.UsageEvents.Event e=new android.app.usage.UsageEvents.Event();long a=0,sum=0;
 while(events!=null&&events.hasNextEvent()){events.getNextEvent(e);int type=e.getEventType();
 if(type==1&&pkg[i].equals(e.getPackageName())){if(a==0)a=e.getTimeStamp();}
 else if(a!=0&&(type==15||type==1||(type==2&&pkg[i].equals(e.getPackageName())))){sum+=Math.max(0,e.getTimeStamp()-a);a=0;}}
 return sum+(a!=0?Math.max(0,end-a):0);}
 void complete(){
 int i=pref.getInt("pending",-1);if(i<0)return;long end=System.currentTimeMillis(),from=pref.getLong("epoch",end);
 long n=SystemClock.uptimeMillis()-pref.getLong("begin",0);
 SharedPreferences.Editor ed=pref.edit().remove("pending");
 if(boot()!=pref.getInt("boot",-2)||n<0){ed.apply();return;}
 boolean exact=false;
 if(access()&&end>=from&&end-from<86400000L)try{long f=foreground(i,from,end);if(f>0){exact=true;n=f;}}catch(Exception ignored){}
 String log=i+":"+from+":"+n+":"+(exact?"前台":"估算")+";"+pref.getString("log","");
 String[] parts=log.split(";");if(parts.length>30)log=String.join(";",Arrays.copyOf(parts,30))+";";
 ed.putString("log",log).putLong("total"+i,pref.getLong("total"+i,0)+n).putInt("count"+i,pref.getInt("count"+i,0)+1).apply();}
 String duration(long n){long s=n/1000;return s<60?s+" 秒":s<3600?s/60+" 分 "+s%60+" 秒":s/3600+" 小时 "+s/60%60+" 分";}
 String[] records(){String s=pref.getString("log","");return s.isEmpty()?new String[0]:s.split(";");}
 void history(){
 label("游玩记录",100,223,43,white,true);label("从 Orbit 启动的会话   ·   时长包含应用菜单",465,218,26,dim,false);
 for(int i=0;i<3;i++){int x=100+i*580;box(x,270,552,184,30,0xbb192c47,0);label(names[i],x+32,329,34,accents[i],true);label(duration(pref.getLong("total"+i,0)),x+32,411,43,white,true);label(pref.getInt("count"+i,0)+" 次",x+408,330,26,dim,false);}
 String[] log=records();
 label("最近游玩",100,528,33,white,true);label(access()?"前台统计已授权":"估算模式  ·  打开到返回桌面",1320,525,26,dim,false);
 if(log.length==0)label("启动串流应用并返回后，在这里查看时长",105,682,35,dim,false);
 for(int i=cursor/5*5;i<Math.min(log.length,cursor/5*5+5);i++){
 String[] a=log[i].split(":");int y=562+i%5*69;
 focusBox(100,y,1716,58,!tabFocus&&i==cursor);int color=!tabFocus&&i==cursor?0xff0b1c34:white;
 label(names[Integer.parseInt(a[0])],134,y+40,29,color,true);
 label(new java.text.SimpleDateFormat("MM/dd  HH:mm",Locale.getDefault()).format(new Date(Long.parseLong(a[1]))),648,y+40,28,color,false);
 label(duration(Long.parseLong(a[2])),1140,y+40,28,color,false);label(a[3],1645,y+40,26,color,false);}
 footer("X    统计授权","A    再次启动","Y    控制中心");
 if(!tabFocus)label("Start   清空记录",445,1009,25,dim,false);}
 void resetLog(){
 new AlertDialog.Builder(Deck.this).setTitle("清空 Orbit 游玩记录？").setMessage("仅清空本机 Orbit 的累计时长、次数和最近游玩列表。此操作无法撤销。").setPositiveButton("清空",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
 SharedPreferences.Editor ed=pref.edit().remove("log");
 for(int i=0;i<3;i++){ed.remove("total"+i);ed.remove("count"+i);}
 ed.apply();cursor=0;invalidate();}}).setNegativeButton("取消",null).show();}
 void permission(){
 new AlertDialog.Builder(Deck.this).setTitle("可选的前台时长统计").setMessage("系统的使用情况权限可以读取设备的应用使用记录。Orbit 只在返回时统计本次串流应用的前台时长，结果保存在本机。未授权时使用返回桌面前的估算时长。").setPositiveButton("打开系统设置",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){try{startActivity(new Intent("android.settings.USAGE_ACCESS_SETTINGS"));}catch(Exception e){note("请在系统设置中管理使用情况访问权");}}}).setNegativeButton("返回",null).show();}
 String[] designs={"随平台变化","霜蓝山脊","暮色星环","极光森林","自选壁纸","操作音效","按键震动","启动欢迎动画"};
 void storePage(){
 label("主题与偏好",100,222,44,white,true);label("选择主题立即应用   ·   自选图片只存于掌机",1100,216,26,dim,false);
 for(int i=0;i<8;i++){
 int x=100+(i%4)*435,y=i<4?276:592;
 focusBox(x,y,406,270,!tabFocus&&i==cursor);
 if(i<5){
 c.save();Path path=new Path();path.addRoundRect(new RectF(x+10,y+10,x+396,y+194),19,19,Path.Direction.CW);c.clipPath(path);p.setColor(white);
 if(i==0)for(int j=0;j<3;j++)c.drawBitmap(tiles[j],new Rect(101,0,216,164),new Rect(x+10+j*129,y+10,x+139+j*129,y+194),p);
 else if(i<4)c.drawBitmap(tiles[i-1],null,new Rect(x+10,y+10,x+396,y+194),p);
 else if(userPic!=null)c.drawBitmap(userPic,null,new Rect(x+10,y+10,x+396,y+194),p);
 else {c.drawColor(0xff213855);label("+",x+176,y+134,86,white,false);}
 c.restore();}
 int color=!tabFocus&&i==cursor?0xff0b1834:white;
 if(i>=5){boolean enabled=i==5?sound:i==6?rumble:pref.getBoolean("intro",true);
 label(i==6&&(motor==null||!motor.hasVibrator())?"不可用":enabled?"开启":"关闭",x+25,y+127,43,color,true);
 box(x+282,y+81,94,48,24,enabled?0xff329c94:0xff516380,0);p.setColor(white);c.drawCircle(x+(enabled?351:307),y+105,18,p);}
 label(designs[i],x+25,y+244,30,color,true);
 if(theme==i)label("当前",x+310,y+243,24,color,false);}
 footer("X    预览欢迎","A    应用","Y    控制中心");}
 void preset(){
 if(cursor<4){theme=cursor;pref.edit().putInt("theme",theme).apply();note("已应用 "+designs[theme]);}
 else if(cursor==4){try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),88);}catch(Exception e){note("没有图片选择器");}}
 else if(cursor==5){sound=!sound;pref.edit().putBoolean("sound",sound).apply();if(sound)audio.playSoundEffect(0);}
 else if(cursor==6){rumble=!rumble;pref.edit().putBoolean("rumble",rumble).apply();if(rumble)feedback(true);}
 else pref.edit().putBoolean("intro",!pref.getBoolean("intro",true)).apply();invalidate();}
 void importPhoto(final android.net.Uri uri){
 new Thread(new Runnable(){public void run(){try{
 BitmapFactory.Options opt=new BitmapFactory.Options();opt.inJustDecodeBounds=true;
 try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opt);}
 if(opt.outWidth<=0||opt.outHeight<=0)throw new IOException();
 opt.inSampleSize=1;while(Math.max(opt.outWidth,opt.outHeight)/opt.inSampleSize>3200)opt.inSampleSize*=2;
 opt.inJustDecodeBounds=false;Bitmap input;
 try(InputStream in=getContentResolver().openInputStream(uri)){input=BitmapFactory.decodeStream(in,null,opt);}
 if(input==null)throw new IOException();
 final Bitmap out=Bitmap.createBitmap(1920,1080,Bitmap.Config.ARGB_8888);Canvas cc=new Canvas(out);
 float z=Math.max(1920f/input.getWidth(),1080f/input.getHeight());float w=input.getWidth()*z,h=input.getHeight()*z;
 cc.drawBitmap(input,null,new RectF(960-w/2,540-h/2,960+w/2,540+h/2),new Paint(3));cc.drawColor(0x66051020);
 File tmp=new File(getFilesDir(),"temp.jpg");try(FileOutputStream stream=new FileOutputStream(tmp)){if(!out.compress(Bitmap.CompressFormat.JPEG,92,stream))throw new IOException();}
 if(!tmp.renameTo(new File(getFilesDir(),"photo.jpg")))throw new IOException();
 post(new Runnable(){public void run(){userPic=out;theme=4;pref.edit().putInt("theme",4).apply();open(0);}});
 }catch(Exception ex){post(new Runnable(){public void run(){note("无法读取图片，原主题已保留");}});}}}).start();}
 String latency="按 A 测试",loss="等待测试",temp="—",ram="—",rate="—",cpu="—";
 long lastWall,lastCpu;boolean busy;
 void readSystem(){
 Intent info=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
 if(info!=null)temp=info.getIntExtra("temperature",0)/10f+" °C";
 ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
 ram=String.format(Locale.US,"%.1f / %.1f GB",mi.availMem/1073741824d,mi.totalMem/1073741824d);
 rate=Math.round(getWindowManager().getDefaultDisplay().getRefreshRate())+" Hz";
 long wall=SystemClock.elapsedRealtime(),used=android.os.Process.getElapsedCpuTime();
 if(lastWall>0&&wall>lastWall)cpu=String.format(Locale.US,"%.1f %%",100d*(used-lastCpu)/(wall-lastWall));
 lastWall=wall;lastCpu=used;}
 void monitor(){
 label("设备监测",100,226,44,white,true);label("本机采样   /   每 2 秒刷新",1450,220,25,dim,false);
 String[] heads={"电池温度","可用内存 / 总量","屏幕刷新率","Orbit CPU · 单核占比","网络连接","可用存储","网关平均往返","网关丢包率"};
 String[] v={temp,ram,rate,cpu,values[0],values[2],latency,loss};
 for(int i=0;i<8;i++){int x=100+i%4*435,y=285+i/4*196;box(x,y,409,174,24,0xbb182a44,0);
 label(heads[i],x+27,y+55,26,dim,false);label(v[i],x+27,y+125,39,i>=6?accents[sel]:white,true);}
 box(100,737,367,96,48,tabFocus?0xff273853:white,0);label(busy?"正在测试…":"测试网关延迟",158,798,35,tabFocus?white:0xff0c1b35,true);
 label("仅测试掌机到本地网关，发送 5 次 Ping。结果不代表游戏服务器延迟。",530,795,28,dim,false);
 footer("X    刷新","A    测试","Y    控制中心");}
 void ping(){
 if(busy)return;busy=true;latency="测速中";loss="…";invalidate();
 new Thread(new Runnable(){public void run(){
 String ms="无网关",drop="—";
 try{
 android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
 android.net.Network net=cm.getActiveNetwork();android.net.LinkProperties props=cm.getLinkProperties(net);
 if(props!=null)for(android.net.RouteInfo route:props.getRoutes())if(route.isDefaultRoute()&&route.getGateway() instanceof java.net.Inet4Address&&route.getGateway().isSiteLocalAddress()){
 java.lang.Process proc=new ProcessBuilder("/system/bin/ping","-c","5","-W","1","-w","8",route.getGateway().getHostAddress()).redirectErrorStream(true).start();
 if(!proc.waitFor(10,java.util.concurrent.TimeUnit.SECONDS))proc.destroy();
 BufferedReader br=new BufferedReader(new InputStreamReader(proc.getInputStream()));String line;int ok=0;float sum=0;boolean sent=false;
 java.util.regex.Pattern pattern=java.util.regex.Pattern.compile("time[=<]([0-9.]+)");
 while((line=br.readLine())!=null){if(line.contains("packets transmitted"))sent=true;java.util.regex.Matcher m=pattern.matcher(line);if(m.find()){ok++;sum+=Float.parseFloat(m.group(1));}}
 br.close();ms=ok>0?String.format(Locale.US,"%.1f ms",sum/ok):sent?"无应答":"不可用";drop=sent?(5-ok)*20+" %":"—";break;}}
 catch(Exception e){ms="测试失败";}
 final String result=ms,lost=drop;post(new Runnable(){public void run(){latency=result;loss=lost;busy=false;invalidate();}});}}).start();}
String group(Entry e){return pref.getString("group:"+e.key(),"");}
 void folders(final Entry target){
 final ArrayList<String> choices=new ArrayList<>();choices.add(target==null?"全部应用":"移出文件夹");
 if(target!=null)choices.add("新建文件夹");
 for(Entry e:entries)if(!group(e).isEmpty()&&!choices.contains(group(e)))choices.add(group(e));
 new AlertDialog.Builder(Deck.this).setTitle(target==null?"打开文件夹":"移动到文件夹").setItems(choices.toArray(new String[0]),new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int i){
 if(target==null){folder=i==0?"":choices.get(i);cursor=0;refreshList();invalidate();return;}
 if(i==1){final android.widget.EditText t=new android.widget.EditText(Deck.this);t.setHint("输入名称");t.setSingleLine();t.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(12)});
 new AlertDialog.Builder(Deck.this).setTitle("新建文件夹").setView(t).setPositiveButton("保存",new DialogInterface.OnClickListener(){public void onClick(DialogInterface di,int w){String name=t.getText().toString().trim();if(name.length()>0&&!Arrays.asList("全部应用","新建文件夹","移出文件夹").contains(name))assign(target,name);else note("请换一个文件夹名称");}}).setNegativeButton("取消",null).show();}
 else assign(target,i==0?"":choices.get(i));}}).show();}
 void assign(Entry e,String name){pref.edit().putString("group:"+e.key(),name).apply();refreshList();invalidate();note(name.isEmpty()?"已移出文件夹":"已加入 "+name);}
 void organize(){
 if(shown.isEmpty()){folders(null);return;}
 final Entry item=shown.get(cursor);
 new AlertDialog.Builder(Deck.this).setTitle(item.name+(group(item).isEmpty()?"":"  ·  "+group(item))).setItems(new String[]{"移至首位","向前移动","向后移动","移入或移出文件夹","打开文件夹","应用信息"},new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int i){
 if(i==3){folders(item);return;}if(i==4){page=1;folders(null);refreshList();return;}if(i==5){appInfo();return;}
 int n=i==0?0:Math.max(0,Math.min(shown.size()-1,cursor+(i==1?-1:1)));
 int dest=entries.indexOf(shown.get(n));entries.remove(item);entries.add(dest,item);
 SharedPreferences.Editor ed=pref.edit();int j=0;for(Entry a:entries)ed.putInt("rank:"+a.key(),j++);ed.apply();refreshList();cursor=n;invalidate();}}).show();}
 void special(){
 if(page==4){if(records().length>0){choose(Integer.parseInt(records()[cursor].split(":")[0]));launch();}}
 if(page==5)preset();
 if(page==6)ping();}
 void extraX(){
 if(page==1||page==2)favorite();else if(page==4)permission();
 else if(page==5){open(0);welcomePending=true;}
 else if(page==6){statusAt=0;invalidate();}else toggle();}

 int page=0,cursor=0;
 String[] tabs={"串流","应用库","收藏","控制中心","游玩","主题","监测"};
 String[] controls={"音量  −","音量  ＋","Wi-Fi","蓝牙","显示与亮度","存储管理","应用管理","系统设置","Console Launcher","原厂掌机模式","默认桌面","动态背景"};
 String[] actions={"","","WIFI_SETTINGS","BLUETOOTH_SETTINGS","DISPLAY_SETTINGS","INTERNAL_STORAGE_SETTINGS","MANAGE_APPLICATIONS_SETTINGS","SETTINGS"};
 class Entry {
 ComponentName id;String name;android.graphics.drawable.Drawable icon;
 Entry(android.content.pm.ResolveInfo r){
 id=new ComponentName(r.activityInfo.packageName,r.activityInfo.name);
 name=r.loadLabel(getPackageManager()).toString();
 icon=r.loadIcon(getPackageManager());}
 String key(){return id.flattenToString();}
 }
 ArrayList<Entry> entries=new ArrayList<>(),shown=new ArrayList<>();
 Set<String> likes=new HashSet<>();
 boolean appsReady;
 void scan(){
 entries.clear();
 for(android.content.pm.ResolveInfo r:getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
 if(!getPackageName().equals(r.activityInfo.packageName))entries.add(new Entry(r));}
 entries.sort(new Comparator<Entry>(){public int compare(Entry a,Entry b){int diff=Integer.compare(pref.getInt("rank:"+a.key(),99999),pref.getInt("rank:"+b.key(),99999));return diff==0?a.name.compareToIgnoreCase(b.name):diff;}});
 if(!getPreferences(0).contains("stars")){
 for(Entry e:entries)for(int i=0;i<3;i++)if(pkg[i].equals(e.id.getPackageName()))likes.add(e.key());
 saveLikes();}
 else likes=new HashSet<>(getPreferences(0).getStringSet("stars",Collections.emptySet()));
 appsReady=true;
 }
 void saveLikes(){getPreferences(0).edit().putStringSet("stars",new HashSet<>(likes)).apply();}
 void refreshList(){
 shown.clear();for(Entry e:entries)if(page==1?(folder.isEmpty()||folder.equals(group(e))):likes.contains(e.key()))shown.add(e);
 if(page==1&&shown.isEmpty()&&!folder.isEmpty()){folder="";shown.addAll(entries);}
 cursor=Math.max(0,Math.min(cursor,shown.size()-1));}
 boolean tabFocus;
 void open(int n){
 dismissWelcome();
 start=0;old=sel;
 tabFocus=false;
 page=(n+7)%7;cursor=0;stick=false;folder="";
 if(page==6){lastWall=0;cpu="采样中";}if(page==1||page==2){if(!appsReady)scan();refreshList();}
 statusAt=0;invalidate();}
 void favorite(){
 if(shown.isEmpty())return;String k=shown.get(cursor).key();
 if(!likes.remove(k))likes.add(k);saveLikes();refreshList();invalidate();}
 void move(int x,int y){
 dismissWelcome();
 if(tabFocus){
 if(x!=0){open(page+x);tabFocus=true;}
 else if(y>0)tabFocus=false;
 invalidate();return;}
 if(page==0){if(y!=0)open(y>0?1:4);else shift(x);return;}
 int cols=page==4?1:page==5||page==3?4:6,n=page==3?controls.length:page==4?records().length:page==5?8:page==6?0:shown.size();
 if(y<0&&(n==0||cursor<cols)){tabFocus=true;invalidate();return;}
 if(n==0)return;
 if(y>0&&cursor/cols==(n-1)/cols)return;
 cursor=Math.min(n-1,(cursor+x+y*cols+n)%n);invalidate();}
 void nav(int accent){
 for(int i=0;i<7;i++){
 int x=354+i*158;
 if(i==page)box(x,56,150,69,35,tabFocus?white:0x32ffffff,0);
 float w=tabs[i].length()*30;
 label(tabs[i],x+75-w/2,102,30,i==page?(tabFocus?0xff0b1834:white):dim,i==page);
 if(i==page)box(x+59,135,32,4,2,accent,0);}
 }
 String fit(String s,int width){
 p.setTextSize(29);p.setTypeface(Typeface.DEFAULT_BOLD);
 if(p.measureText(s)<=width)return s;
 return s.substring(0,p.breakText(s,true,width-36,null))+"…";}
 void focusBox(float x,float y,float w,float h,boolean focus){
 box(x,y,w,h,26,focus?0xeaf4faff:0xaa17243b,0);
 if(focus)box(x-6,y-6,w+12,h+12,31,accents[sel],3);}
 void library(){
 int first=cursor/18*18;
 label(page==1?(folder.isEmpty()?"全部应用":folder):"我的收藏",100,231,39,white,true);
 if(page==1){box(704,178,320,76,38,0x48132345,0);label("Select    文件夹  ▾",740,227,28,white,true);}
 label(shown.size()+" 个入口     "+(first/18+1)+" / "+Math.max(1,(shown.size()+17)/18),1550,224,27,white,false);
 if(shown.isEmpty())label("在应用库选中应用后，按 X 加入收藏",100,410,37,white,false);
 for(int i=first;i<Math.min(first+18,shown.size());i++){
 Entry e=shown.get(i);int x=100+(i%6)*290,y=275+((i-first)/6)*210;
 boolean selNow=!tabFocus&&i==cursor;
 focusBox(x,y,265,182,selNow);
 if(e.icon!=null){e.icon.setBounds(x+88,y+18,x+178,y+108);e.icon.draw(c);}
 if(likes.contains(e.key()))label("★",x+211,y+46,31,selNow?0xff2353a4:0xffffd682,true);
 String title=fit(e.name,239);float width=p.measureText(title);
 label(title,x+(265-width)/2,y+152,29,selNow?0xff0d1b34:white,true);
 }
 footer("X    收藏 / 取消","A    打开","Y    控制中心");
 if(!tabFocus)label("Start   整理",447,1009,26,dim,false);
 }
 void tabHint(){label("←   →     切换标签",100,1009,29,white,true);label("↓   /   A     进入当前页面",1380,1009,29,white,true);} void footer(String x,String a,String y){if(tabFocus){tabHint();return;}
 box(100,929,1720,1,0,0x55ffffff,0);
 label("L1  /  R1    切换栏目",100,1009,28,dim,false);
 label(x,730,1009,27,white,true);label(a,1070,1009,27,white,true);label(y,1320,1009,27,white,true);label("B    首页",1675,1009,27,dim,false);}
 android.media.AudioManager audio=(android.media.AudioManager)getSystemService(AUDIO_SERVICE);
 String[] values={"","","",""};
 void stats(){
 android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
 android.net.NetworkCapabilities net=cm.getNetworkCapabilities(cm.getActiveNetwork());
 values[0]=net==null?"未连接":net.hasTransport(1)?"Wi-Fi":net.hasTransport(3)?"以太网":"已连接";
 values[1]=audio.getStreamVolume(3)*100/Math.max(1,audio.getStreamMaxVolume(3))+"%";
 StatFs fs=new StatFs(Environment.getDataDirectory().getPath());
 values[2]=String.format(Locale.US,"%.1f GB",fs.getAvailableBytes()/1073741824d);
 BatteryManager bm=(BatteryManager)getSystemService(BATTERY_SERVICE);
 values[3]=percent+(bm.isCharging()?"   充电中":"   电池供电");}
 void dashboard(){
 String[] headers={"网络连接","媒体音量","可用存储","电池"};
 for(int i=0;i<4;i++){
 int x=100+i*435;box(x,193,411,171,29,0x501c3457,0);
 label(headers[i],x+30,249,27,dim,false);label(values[i],x+30,321,41,white,true);}
 for(int i=0;i<12;i++){
 int x=100+i%4*435,y=410+i/4*135;
 focusBox(x,y,411,110,!tabFocus&&cursor==i);
 label(controls[i]+(i==11?(motion?"    开":"    关"):""),x+27,y+69,32,!tabFocus&&cursor==i?0xff09152a:white,true);}
 label("原厂掌机模式确认切换后会更改默认桌面",102,876,26,dim,false);
 footer("X    动效","A    确认","Y    收起");}
 void activate(){if(page>=4){special();return;}
 if(page==0){launch();return;}
 try{
 Intent it;
 if(page!=3){
 if(shown.isEmpty())return;
 it=Intent.makeMainActivity(shown.get(cursor).id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
 }else if(cursor<2){
 audio.adjustStreamVolume(3,cursor==0?-1:1,0);statusAt=0;invalidate();return;
 }else if(cursor==11){toggle();return;}
 else if(cursor==8||cursor==9)it=getPackageManager().getLaunchIntentForPackage(pkg[cursor-5]);
 else it=new Intent("android.settings."+(cursor==10?"HOME_SETTINGS":actions[cursor]));
 if(it==null)throw new ActivityNotFoundException();via(it);
 }catch(Exception e){Toast.makeText(Deck.this,"无法打开该入口，请检查系统设置",Toast.LENGTH_SHORT).show();}}
 public boolean onKeyDown(int k,KeyEvent e){
 if(e.getRepeatCount()>0&&!(k>=19&&k<=22&&e.getRepeatCount()%3==0))return true;
 dismissWelcome();if(k==96||k==99||k==100||k==108||k==102||k==103||(k>=19&&k<=23))feedback(k==96||k==23);
 if(tabFocus){
 switch(k){
 case 102:case 103:move(k==102?-1:1,0);return true;
 case 96:case 23:case 66:case 97:case 4:tabFocus=false;invalidate();return true;
 case 99:case 108:case 109:return true;
 }}
 switch(k){
 case 21:case 22:move(k==21?-1:1,0);break;
 case 19:case 20:move(0,k==19?-1:1);break;
 case 102:case 103:open(page+(k==102?-1:1));break;
 case 99:extraX();break;
 case 96:case 23:case 66:activate();break;
 case 109:if(page==1){folders(null);break;}return false;case 108:if(page==4){resetLog();break;}if(page==1||page==2){organize();break;}if(page==0){open(4);break;}
 case 100:case 82:open(page==3?0:3);break;
 case 97:case 4:onBackPressed();break;default:return false;}
 invalidate();return true;}
 public boolean onGenericMotionEvent(MotionEvent e){
 if(!e.isFromSource(InputDevice.SOURCE_JOYSTICK))return false;
 float x=e.getAxisValue(0),y=e.getAxisValue(1);
 if(Math.abs(x)<.3)x=e.getAxisValue(15);if(Math.abs(y)<.3)y=e.getAxisValue(16);
 float v=Math.max(Math.abs(x),Math.abs(y));
 if(v<.3)stick=false;else if(!stick&&v>.65){feedback(false);if(Math.abs(x)>Math.abs(y))move(x>0?1:-1,0);else move(0,y>0?1:-1);stick=true;}return true;}
 void appInfo(){
 if(shown.isEmpty())return;
 try{startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS",android.net.Uri.fromParts("package",shown.get(cursor).id.getPackageName(),null)));}
 catch(ActivityNotFoundException e){Toast.makeText(Deck.this,"应用信息不可用",Toast.LENGTH_SHORT).show();}}
 float downY;
 public boolean onTouchEvent(MotionEvent e){
 float x=e.getX()*1920/getWidth(),y=e.getY()*1080/getHeight();
 if(e.getAction()==0){tabFocus=false;invalidate();downX=x;downY=y;}
 if(e.getAction()!=1)return true;
 dismissWelcome();feedback(false);
 if(y<155&&x>=354&&x<1460)open((int)((x-354)/158));
 else if(page==1&&y>=165&&y<265&&x>680&&x<1050)folders(null);
 else if(page==4&&Math.abs(y-downY)<=80&&y>=562&&y<907){int n=cursor/5*5+(int)((y-562)/69);if(n<records().length){cursor=n;special();}}
 else if(page==4&&y>=250&&y<465&&x>=100&&x<1840){choose((int)((x-100)/580));launch();}
 else if(page==4&&Math.abs(y-downY)>80)cursor=Math.max(0,Math.min(records().length-1,cursor+(y<downY?5:-5)));
 else if(page==5&&x>=100&&x<1840&&y>=275&&y<865){cursor=(int)((x-100)/435)+(y>=580?4:0);preset();}
 else if(page==6&&y>720&&y<870&&x<500)ping();
 else if(page==0&&Math.abs(x-downX)>105)shift(x<downX?1:-1);
 else if(page==0&&y>180&&y<400&&x>=90&&x<965)choose(Math.min(2,(int)((x-90)/292)));
 else if(page==0&&y>736&&y<860&&x>80&&x<430)launch();
 else if(y>935){
 if(x>1600)onBackPressed();else if(x>1250)open(page==3?0:3);
 else if(x>1040)activate();else if(x>680)extraX();
 else if(x>410&&page==4)resetLog();else if(x>410&&(page==1||page==2))organize();
 else if(page==0&&x>=340&&x<520)shift(1);
 else if(page==0&&x>=520)open(1);
 else if(x<600)open(page+1);}
 else if(page==3&&x>=100&&x<1840&&y>=410&&y<815&&(x-100)%435<411&&(y-410)%135<110){
 cursor=(int)((y-410)/135)*4+(int)((x-100)/435);activate();}
 else if(page==1||page==2){
 if(Math.abs(y-downY)>90||Math.abs(x-downX)>105){
 int delta=Math.abs(y-downY)>90?(y<downY?18:-18):(x<downX?18:-18);
 cursor=Math.max(0,Math.min(shown.size()-1,cursor+delta));}
 else if(x>=100&&x<1840&&y>=275&&y<905&&(x-100)%290<265&&(y-275)%210<182){
 int index=cursor/18*18+(int)((y-275)/210)*6+(int)((x-100)/290);
 if(index<shown.size()){cursor=index;if(e.getEventTime()-e.getDownTime()>500)organize();else if((x-100)%290>199&&(y-275)%210<60)favorite();else activate();}}}
 invalidate();return true;}
 }
}
