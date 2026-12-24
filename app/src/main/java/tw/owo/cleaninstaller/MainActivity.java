package tw.owo.cleaninstaller;
import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.app.*;import android.content.*;import android.content.pm.PackageInfo;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;import java.io.*;import java.security.MessageDigest;import java.util.Locale;import java.util.concurrent.atomic.AtomicBoolean;
public class MainActivity extends Activity {
 private static final int PICK=10; private LinearLayout root;private TextView status;private EditText packageName;private Button prepare,install,direct,diagnose,retry;private CheckBox sourceHint;private String inspectedPackage;private File selected,ready;private volatile boolean busy; private boolean installPending=false; private int checkAttempts=0; private final Handler checkHandler=new Handler(Looper.getMainLooper());private AtomicBoolean cancelled=new AtomicBoolean();
 @Override public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(18),dp(16),dp(26));sc.setBackgroundColor(Color.rgb(255,248,238));sc.addView(root);setContentView(sc);
  TextView title=new TextView(this);title.setText("OwO Car Auto APK Installer");title.setTextSize(22);title.setSingleLine(true);title.setMaxLines(1);title.setAutoSizeTextTypeUniformWithConfiguration(12,22,1,android.util.TypedValue.COMPLEX_UNIT_SP);title.setTypeface(null,Typeface.BOLD);title.setTextColor(Color.rgb(181,87,122));title.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);title.setPadding(0,dp(8),0,dp(14));root.addView(title);
  button("1. 選取 APK 安裝套件",()->{if(!busy){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/vnd.android.package-archive").addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/vnd.android.package-archive","application/octet-stream"});startActivityForResult(i,PICK);}});
  packageName=new EditText(this);packageName.setSingleLine(true);packageName.setHint("tw.owo.carstream.test");packageName.setTextSize(15);packageName.setTextColor(Color.rgb(107,66,38));packageName.setHintTextColor(Color.rgb(168,139,118));packageName.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);packageName.setPadding(dp(16),0,dp(16),0);packageName.setBackground(round(Color.WHITE,Color.rgb(243,215,194),18));fieldLabel("自訂 APK 套件名稱");root.addView(packageName,new LinearLayout.LayoutParams(-1,dp(54)));
  prepare=button("2. 修改套件識別名稱與私有金鑰重簽",this::transform);prepare.setEnabled(false);
  direct=button("3. 安裝原始套件（保留原始簽章）",this::installOriginal);direct.setEnabled(false);
  install=button("4. 安裝修改套件（使用新簽章）",this::install);install.setEnabled(false);
  sourceHint=new CheckBox(this);sourceHint.setText("請求標記 Google Play 安裝來源");sourceHint.setTextColor(Color.rgb(107,66,38));sourceHint.setTextSize(15);sourceHint.setSingleLine(true);sourceHint.setMaxLines(1);sourceHint.setAutoSizeTextTypeUniformWithConfiguration(8,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);sourceHint.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);sourceHint.setPadding(0,0,0,0);LinearLayout srcRow=new LinearLayout(this);srcRow.setOrientation(LinearLayout.HORIZONTAL);srcRow.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);srcRow.setPadding(dp(20),0,dp(14),0);srcRow.setBackground(round(Color.rgb(255,253,248),Color.rgb(243,215,194),24));srcRow.setOnClickListener(v->sourceHint.toggle());srcRow.addView(sourceHint,new LinearLayout.LayoutParams(0,-1,1f));addSpace(10);root.addView(srcRow,new LinearLayout.LayoutParams(-1,dp(54)));
  diagnose=button("5. 檢測應用程式安裝來源",this::diagnose);diagnose.setEnabled(false);
  retry=button("6. 呼叫系統套件安裝器重新安裝",this::install);retry.setEnabled(false);
  status=logView("【尚未選擇 APK】");logButtons();
  disclaimer();
 }
 private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
 private GradientDrawable round(int fill,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));d.setStroke(dp(2),stroke);return d;}
 private void addSpace(int height){View v=new View(this);root.addView(v,new LinearLayout.LayoutParams(1,dp(height)));}
 private TextView text(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(15);t.setTextColor(Color.rgb(107,66,38));t.setPadding(dp(18),dp(22),dp(18),dp(22));t.setBackground(round(Color.rgb(255,253,248),Color.rgb(243,215,194),24));addSpace(12);root.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
 private Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setSingleLine(true);b.setMaxLines(1);b.setAutoSizeTextTypeUniformWithConfiguration(6,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setAllCaps(false);b.setTypeface(null,Typeface.BOLD);b.setTextColor(Color.WHITE);b.setBackground(round(Color.rgb(236,122,156),Color.rgb(181,87,122),24));b.setStateListAnimator(null);b.setElevation(0f);b.setTranslationZ(0f);b.setPadding(dp(20),dp(6),dp(14),dp(6));addSpace(10);root.addView(b,new LinearLayout.LayoutParams(-1,dp(54)));b.setOnClickListener(v->r.run());return b;}
 private static String nv(String v){return v==null||v.length()==0?"無":v;}
 private void fieldLabel(String s){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(14);t.setSingleLine(true);t.setMaxLines(1);t.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);t.setTypeface(null,Typeface.BOLD);t.setTextColor(Color.rgb(181,87,122));t.setPadding(dp(16),0,dp(6),dp(6));
  addSpace(10);root.addView(t,new LinearLayout.LayoutParams(-1,-2));
 }
 private FitLogView logView(String first){
  FitLogView f=new FitLogView(this);f.setTextSize(13);f.setTypeface(Typeface.MONOSPACE);f.setTextColor(Color.rgb(107,66,38));f.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);f.setMinHeight(dp(54));f.setPadding(dp(16),dp(14),dp(16),dp(14));
  GradientDrawable d=new GradientDrawable();d.setColor(Color.rgb(255,243,220));d.setCornerRadius(dp(22));d.setStroke(dp(2),Color.rgb(232,176,122),dp(7),dp(4));f.setBackground(d);
  addSpace(12);root.addView(f,new LinearLayout.LayoutParams(-1,-2));f.setText(first);return f;
 }
 private Button logButton(String s,int fill,int stroke,int textColor,Runnable r){
  Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setSingleLine(true);b.setMaxLines(1);b.setAutoSizeTextTypeUniformWithConfiguration(6,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);b.setGravity(Gravity.CENTER);b.setAllCaps(false);b.setTypeface(null,Typeface.BOLD);b.setTextColor(textColor);
  GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(24));d.setStroke(Math.max(1,dp(2)*3/4),stroke);b.setBackground(d);b.setStateListAnimator(null);b.setElevation(0f);b.setTranslationZ(0f);
  b.setPadding(dp(14),dp(6),dp(14),dp(6));b.setOnClickListener(v->r.run());return b;
 }
 private void logButtons(){
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
  Button copy=logButton("複製",Color.rgb(255,234,240),Color.rgb(236,122,156),Color.rgb(181,87,122),this::copyLog);
  Button clear=logButton("清除",Color.rgb(255,240,243),Color.rgb(224,108,108),Color.rgb(224,108,108),this::clearLog);
  row.addView(copy,new LinearLayout.LayoutParams(0,-1,1f));
  row.addView(new View(this),new LinearLayout.LayoutParams(dp(8),1));
  row.addView(clear,new LinearLayout.LayoutParams(0,-1,1f));
  addSpace(10);root.addView(row,new LinearLayout.LayoutParams(-1,dp(54)));
 }
 private void copyLog(){
  String text=((FitLogView)status).fullText();
  if(text.length()==0){Toast.makeText(this,"沒有可複製的訊息。",Toast.LENGTH_SHORT).show();return;}
  try{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("操作日誌",text));Toast.makeText(this,"訊息已複製。",Toast.LENGTH_SHORT).show();}
  catch(Exception e){Toast.makeText(this,"複製失敗：內容過大（"+text.length()+" 字），超過系統剪貼簿上限。",Toast.LENGTH_SHORT).show();}
 }
 private void clearLog(){status.setText("");Toast.makeText(this,"訊息已清除。",Toast.LENGTH_SHORT).show();}
 private void disclaimer(){
  FitLogView t=new FitLogView(this);t.setFit(true);t.setBoldFirst(true);t.setTextSize(12);t.setTextColor(Color.rgb(140,104,82));t.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);t.setPadding(dp(16),dp(14),dp(16),dp(14));t.setBackground(round(Color.rgb(255,253,248),Color.rgb(243,215,194),22));
  addSpace(16);root.addView(t,new LinearLayout.LayoutParams(-1,-2));
  t.setText("【免責聲明】\n僅限處理自有或已取得授權的 APK。\n修改套件名稱並重簽會改變 APK 身分。\n重簽後無法覆蓋原作者版本。\n可能造成登入、更新或簽章驗證失效。\n安裝來源標記僅為請求，非 Google Play 下載紀錄。\n不保證車機顯示，使用後果由使用者自行承擔。");
 }
 // Display-only TextView (Shopping Helper log behaviour): one text line per row with one blank row between lines.
 // Log card (fit=false): every line keeps the SAME font size; a line wider than the card ends with "..." (never wraps).
 // Static card (fit=true, disclaimer): one common size for all lines, shrunk only as far as the widest line needs.
 private static class FitLogView extends TextView {
  private String raw="";private boolean rendering,ready,boldFirst,fit;
  FitLogView(Context c){super(c);ready=true;}
  void setBoldFirst(boolean v){boldFirst=v;}
  void setFit(boolean v){fit=v;}
  String fullText(){java.util.ArrayList<String> l=new java.util.ArrayList<>();for(String part:raw.split("\r?\n"))if(part.trim().length()>0)l.add(part.trim());return android.text.TextUtils.join("\n\n",l);}
  @Override public void setText(CharSequence t,BufferType type){if(!ready||rendering){super.setText(t,type);return;}raw=t==null?"":t.toString();render();}
  @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);if(ready&&w!=ow)post(this::render);}
  private String clip(String s,android.graphics.Paint p,int avail){
   if(p.measureText(s)<=avail)return s;
   float dots=p.measureText("...");int lo=0,hi=s.length();
   while(lo<hi){int mid=(lo+hi+1)>>>1;if(p.measureText(s,0,mid)+dots<=avail)lo=mid;else hi=mid-1;}
   if(lo>0&&Character.isHighSurrogate(s.charAt(lo-1)))lo--;
   return s.substring(0,lo)+"...";
  }
  private void render(){
   if(!ready)return;
   java.util.ArrayList<String> lines=new java.util.ArrayList<>();
   for(String part:raw.split("\\r?\\n"))if(part.trim().length()>0)lines.add(part.trim());
   boolean shown=!lines.isEmpty();boolean wasGone=getVisibility()==View.GONE;setVisibility(shown?View.VISIBLE:View.GONE);if(shown&&wasGone)post(this::render);
   int avail=getWidth()-getPaddingLeft()-getPaddingRight();
   android.graphics.Paint p=new android.graphics.Paint(getPaint());p.setTextSize(getTextSize());
   float scale=1f;
   if(fit&&avail>0){float wid=0;for(int i=0;i<lines.size();i++){p.setFakeBoldText(boldFirst&&i==0);wid=Math.max(wid,p.measureText(lines.get(i)));}if(wid>avail)scale=Math.max(0.5f,avail/wid*0.97f);}
   StringBuilder sb=new StringBuilder();
   for(int i=0;i<lines.size();i++){String ln=lines.get(i);if(!fit&&avail>0){p.setFakeBoldText(false);ln=clip(ln,p,avail);}if(i>0)sb.append("\n\n");sb.append(ln);}
   android.text.SpannableString sp=new android.text.SpannableString(sb.toString());
   if(scale<1f&&sp.length()>0)sp.setSpan(new android.text.style.AbsoluteSizeSpan((int)(getTextSize()*scale),false),0,sp.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   if(boldFirst&&!lines.isEmpty())sp.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),0,Math.min(sp.length(),lines.get(0).length()),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   rendering=true;super.setText(sp,BufferType.SPANNABLE);rendering=false;
  }
 }
 @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r!=PICK||result!=RESULT_OK||data==null)return;busy=true;prepare.setEnabled(false);install.setEnabled(false);status.setText("【讀取中】\n正在讀取 APK");Uri uri=data.getData();new Thread(()->{try{File f=new File(getCacheDir(),"source.apk");try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(f)){byte[] buf=new byte[65536];long n=0;int k;while((k=in.read(buf))!=-1){n+=k;if(n>500L*1024*1024)throw new IOException("APK 超過 500 MB");out.write(buf,0,k);}}PackageInfo info=getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(),0);if(info==null)throw new IOException("不是有效的單一 APK");String hash=sha(f);runOnUiThread(()->{selected=f;ready=null;packageName.setText(info.packageName+".owo");status.setText("【讀取完成】\n原包名："+info.packageName+"\n版本："+info.versionName+"\nSHA-256："+hash);busy=false;prepare.setEnabled(true);direct.setEnabled(true);diagnose.setEnabled(true);inspectedPackage=info.packageName;});}catch(Exception e){runOnUiThread(()->{busy=false;status.setText("【讀取失敗】\n"+nv(e.getMessage()));});}}).start();}
 private static String sha(File f)throws Exception{MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}StringBuilder sb=new StringBuilder();for(byte b:md.digest())sb.append(String.format(Locale.ROOT,"%02x",b&255));return sb.toString();}
 private void transform(){if(busy||selected==null)return;String name=packageName.getText().toString().trim();if(!name.matches("[a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)+")){packageName.setError("請填合法包名");return;}
 new AlertDialog.Builder(this).setTitle("確認重製").setMessage("將修改套件名稱並重新簽署，可能影響登入、更新與簽章驗證。\n\n是否繼續？").setNegativeButton("取消",null).setPositiveButton("繼續",(d,w)->{busy=true;prepare.setEnabled(false);install.setEnabled(false);status.setText("【重簽處理中】\n正在重建與簽署");new Thread(()->{File output=new File(getFilesDir(),"ready.apk");try{ApkTransform.transform(this,selected,output,name);PackageInfo info=getPackageManager().getPackageArchiveInfo(output.getAbsolutePath(),0);if(info==null||!name.equals(info.packageName))throw new IOException("輸出包名驗證失敗");String hash=sha(output);runOnUiThread(()->{ready=output;inspectedPackage=name;busy=false;prepare.setEnabled(true);install.setEnabled(true);status.setText("【重簽完成】\n新包名："+name+"\nSHA-256："+hash);});}catch(Exception e){output.delete();runOnUiThread(()->{busy=false;prepare.setEnabled(true);status.setText("【處理失敗】\n"+e.getClass().getSimpleName()+"\n"+nv(e.getMessage()));});}}).start();}).show();}
 private void installOriginal(){if(selected==null||!selected.isFile())return;try{java.nio.file.Files.copy(selected.toPath(),new File(getFilesDir(),"ready.apk").toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);ready=new File(getFilesDir(),"ready.apk");inspectedPackage=getPackageManager().getPackageArchiveInfo(ready.getAbsolutePath(),0).packageName;install();}catch(Exception e){status.setText("【準備失敗】\n"+nv(e.getMessage()));}}
 @Override protected void onResume(){super.onResume();if(installPending){checkAttempts=0;checkHandler.postDelayed(this::checkAfterInstall,800);}}
 @Override protected void onDestroy(){checkHandler.removeCallbacksAndMessages(null);super.onDestroy();}
 private void checkAfterInstall(){
  if(!installPending||isFinishing()||inspectedPackage==null)return;
  try{
   android.content.pm.PackageInfo pkg=getPackageManager().getPackageInfo(inspectedPackage,0);
   android.content.pm.InstallSourceInfo src=getPackageManager().getInstallSourceInfo(inspectedPackage);
   installPending=false;
   String by=src.getInstallingPackageName(),initiated=src.getInitiatingPackageName();
   boolean attributed="com.android.vending".equals(by);
   status.setText("【安裝後檢查】\n套件："+inspectedPackage+"\nInstalled by："+nv(by)+"\nRequested by："+nv(initiated)+"\nOriginating："+nv(src.getOriginatingPackageName())+"\n"+(attributed?"來源符合請求（非 Play 下載證明）":"來源不符，可按第 6 項重新安裝"));
   retry.setEnabled(ready!=null&&ready.isFile());
  }catch(Exception e){
   if(++checkAttempts<6){checkHandler.postDelayed(this::checkAfterInstall,1000);}
   else{installPending=false;status.setText("【未取得安裝來源】\n"+e.getClass().getSimpleName()+"\n可能已取消安裝，可按第 5 項手動檢查");retry.setEnabled(ready!=null&&ready.isFile());}
  }
 }
 private void diagnose(){if(inspectedPackage==null)return;try{
  android.content.pm.InstallSourceInfo src=getPackageManager().getInstallSourceInfo(inspectedPackage);
  status.setText("【安裝來源檢測】\n套件："+inspectedPackage+"\nInstalled by："+nv(src.getInstallingPackageName())+"\nRequested by："+nv(src.getInitiatingPackageName())+"\nOriginating："+nv(src.getOriginatingPackageName())+"\n以上為系統紀錄（非 Play 下載證明）");
 }catch(Exception e){status.setText("【尚未取得安裝來源】\n"+e.getClass().getSimpleName()+"\n套件可能未安裝或受系統限制");}}
 private void install(){if(ready==null||!ready.isFile())return;if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){status.setText("【需要權限】\n請先允許安裝未知應用\n允許後返回，再按一次安裝");startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));return;}Uri uri=ApkProvider.uri(this);Intent i=new Intent(Intent.ACTION_INSTALL_PACKAGE);i.setData(uri);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);i.setClipData(ClipData.newRawUri("APK",uri));if(sourceHint.isChecked()){i.putExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME,"com.android.vending");i.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE,true);}try{installPending=true;checkAttempts=0;retry.setEnabled(false);startActivity(i);status.setText(sourceHint.isChecked()?"【已啟動安裝】\n已請求系統安裝器\n來源標記：Google Play\n安裝完成後自動檢查":"【已啟動安裝】\n已啟動系統安裝器\n安裝完成後自動檢查");}catch(Exception e){installPending=false;status.setText("【無法安裝】\n無法啟動系統安裝器\n"+nv(e.getMessage()));}}
}
