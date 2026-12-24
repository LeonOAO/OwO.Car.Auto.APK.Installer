package tw.owo.cleaninstaller;
import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.app.*;import android.content.*;import android.content.pm.PackageInfo;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;import java.io.*;import java.security.MessageDigest;import java.util.Locale;import java.util.concurrent.atomic.AtomicBoolean;
public class MainActivity extends Activity {
 private static final int PICK=10; private LinearLayout root;private TextView status;private EditText packageName;private Button prepare,install,direct,diagnose,retry;private CheckBox sourceHint;private String inspectedPackage;private File selected,ready;private volatile boolean busy; private boolean installPending=false; private int checkAttempts=0; private final Handler checkHandler=new Handler(Looper.getMainLooper());private AtomicBoolean cancelled=new AtomicBoolean();
 @Override public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(18),dp(16),dp(26));sc.setBackgroundColor(Color.rgb(255,248,238));sc.addView(root);setContentView(sc);
  TextView title=new TextView(this);title.setText("OwO Car Auto APK Installer");title.setTextSize(22);title.setSingleLine(true);title.setMaxLines(1);title.setAutoSizeTextTypeUniformWithConfiguration(12,22,1,android.util.TypedValue.COMPLEX_UNIT_SP);title.setTypeface(null,Typeface.BOLD);title.setTextColor(Color.rgb(181,87,122));title.setGravity(Gravity.CENTER);title.setPadding(0,dp(8),0,dp(14));root.addView(title);
  button("1. 選取 APK 安裝套件",()->{if(!busy){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/vnd.android.package-archive").addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/vnd.android.package-archive","application/octet-stream"});startActivityForResult(i,PICK);}});
  packageName=new EditText(this);packageName.setSingleLine(true);packageName.setHint("tw.owo.carstream.test");packageName.setTextSize(15);packageName.setGravity(Gravity.CENTER);packageName.setTextColor(Color.rgb(107,66,38));packageName.setHintTextColor(Color.rgb(168,139,118));packageName.setPadding(dp(16),dp(14),dp(16),dp(14));packageName.setBackground(round(Color.WHITE,Color.rgb(243,215,194),18));fieldLabel("自訂 APK 套件名稱");root.addView(packageName);
  prepare=button("2. 修改套件識別名稱與私有金鑰重簽",this::transform);prepare.setEnabled(false);
  direct=button("3. 安裝原始套件（保留原始簽章）",this::installOriginal);direct.setEnabled(false);
  install=button("4. 安裝修改套件（使用新簽章）",this::install);install.setEnabled(false);
  sourceHint=new CheckBox(this);sourceHint.setText("請求標記 Google Play 安裝來源");sourceHint.setTextColor(Color.rgb(107,66,38));sourceHint.setTextSize(15);sourceHint.setSingleLine(true);sourceHint.setMaxLines(1);sourceHint.setAutoSizeTextTypeUniformWithConfiguration(8,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);sourceHint.setGravity(Gravity.CENTER);sourceHint.setPadding(0,0,0,0);LinearLayout checkRow=new LinearLayout(this);checkRow.setGravity(Gravity.CENTER);checkRow.setPadding(dp(20),0,dp(20),0);checkRow.setBackground(round(Color.rgb(255,253,248),Color.rgb(243,215,194),24));checkRow.addView(sourceHint,new LinearLayout.LayoutParams(-2,dp(54)));checkRow.setOnClickListener(v->sourceHint.toggle());addSpace(10);root.addView(checkRow,new LinearLayout.LayoutParams(-1,dp(54)));
  diagnose=button("5. 檢測應用程式安裝來源",this::diagnose);diagnose.setEnabled(false);
  retry=button("6. 呼叫系統套件安裝器重新安裝",this::install);retry.setEnabled(false);
  status=text("尚未選擇 APK");
  disclaimer();
 }
 private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
 private GradientDrawable round(int fill,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));d.setStroke(dp(2),stroke);return d;}
 private void addSpace(int height){View v=new View(this);root.addView(v,new LinearLayout.LayoutParams(1,dp(height)));}
 private TextView text(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(15);t.setTextColor(Color.rgb(107,66,38));t.setPadding(dp(18),dp(22),dp(18),dp(22));t.setBackground(round(Color.rgb(255,253,248),Color.rgb(243,215,194),24));addSpace(12);root.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
 private Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setSingleLine(true);b.setMaxLines(1);b.setAutoSizeTextTypeUniformWithConfiguration(6,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);b.setGravity(Gravity.CENTER);b.setAllCaps(false);b.setTypeface(null,Typeface.BOLD);b.setTextColor(Color.WHITE);b.setBackground(round(Color.rgb(236,122,156),Color.rgb(181,87,122),24));b.setPadding(dp(8),dp(6),dp(8),dp(6));addSpace(10);root.addView(b,new LinearLayout.LayoutParams(-1,dp(54)));b.setOnClickListener(v->r.run());return b;}
 private void showStatus(String value){status.setText(value.replaceAll("\\n+","\\n\\n"));}
 private void fieldLabel(String s){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(14);t.setGravity(Gravity.CENTER);t.setSingleLine(true);t.setMaxLines(1);t.setTypeface(null,Typeface.BOLD);t.setTextColor(Color.rgb(181,87,122));t.setPadding(dp(6),0,dp(6),dp(6));
  addSpace(10);root.addView(t,new LinearLayout.LayoutParams(-1,-2));
 }
 private void disclaimer(){
  String head="免責聲明\n\n";
  String body="本工具僅處理你自行選取的 APK，請只用於你擁有或已取得授權修改的 APK。修改套件識別名稱並重新簽署會改變 APK 身分，無法覆蓋原作者版本，可能造成登入、更新、Provider 或簽章檢查失效。安裝來源標記只是向系統提出的請求，不代表 Google Play 真實下載紀錄，也不保證車機顯示。使用本工具所造成的任何損失或後果，由使用者自行承擔。";
  android.text.SpannableString sp=new android.text.SpannableString(head+body);
  sp.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),0,head.length()-1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  sp.setSpan(new android.text.style.AbsoluteSizeSpan(14,true),0,head.length()-1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  TextView t=new TextView(this);t.setText(sp);t.setTextSize(12);t.setLineSpacing(0,1.15f);t.setTextColor(Color.rgb(140,104,82));t.setPadding(dp(18),dp(16),dp(18),dp(16));t.setBackground(round(Color.rgb(255,253,248),Color.rgb(243,215,194),20));addSpace(16);root.addView(t,new LinearLayout.LayoutParams(-1,-2));
 }
 @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r!=PICK||result!=RESULT_OK||data==null)return;busy=true;prepare.setEnabled(false);install.setEnabled(false);showStatus("正在讀取 APK...");Uri uri=data.getData();new Thread(()->{try{File f=new File(getCacheDir(),"source.apk");try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(f)){byte[] buf=new byte[65536];long n=0;int k;while((k=in.read(buf))!=-1){n+=k;if(n>500L*1024*1024)throw new IOException("APK 超過 500 MB");out.write(buf,0,k);}}PackageInfo info=getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(),0);if(info==null)throw new IOException("不是有效的單一 APK");String hash=sha(f);runOnUiThread(()->{selected=f;ready=null;packageName.setText(info.packageName+".owo");showStatus("原包名: "+info.packageName+"\n版本: "+info.versionName+"\nSHA-256: "+hash);busy=false;prepare.setEnabled(true);direct.setEnabled(true);diagnose.setEnabled(true);inspectedPackage=info.packageName;});}catch(Exception e){runOnUiThread(()->{busy=false;showStatus("讀取失敗: "+e.getMessage());});}}).start();}
 private static String sha(File f)throws Exception{MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}StringBuilder sb=new StringBuilder();for(byte b:md.digest())sb.append(String.format(Locale.ROOT,"%02x",b&255));return sb.toString();}
 private void transform(){if(busy||selected==null)return;String name=packageName.getText().toString().trim();if(!name.matches("[a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)+")){packageName.setError("請填合法包名");return;}
 new AlertDialog.Builder(this).setTitle("確認重製").setMessage("將修改套件名稱並重新簽署，可能影響登入、更新與簽章驗證。是否繼續？").setNegativeButton("取消",null).setPositiveButton("繼續",(d,w)->{busy=true;prepare.setEnabled(false);install.setEnabled(false);showStatus("離線重建與簽署中...");new Thread(()->{File output=new File(getFilesDir(),"ready.apk");try{ApkTransform.transform(this,selected,output,name);PackageInfo info=getPackageManager().getPackageArchiveInfo(output.getAbsolutePath(),0);if(info==null||!name.equals(info.packageName))throw new IOException("輸出包名驗證失敗");String hash=sha(output);runOnUiThread(()->{ready=output;inspectedPackage=name;busy=false;prepare.setEnabled(true);install.setEnabled(true);showStatus("重簽完成\n"+name+"\nSHA-256: "+hash);});}catch(Exception e){output.delete();runOnUiThread(()->{busy=false;prepare.setEnabled(true);showStatus("處理失敗: "+e.getClass().getSimpleName()+": "+e.getMessage());});}}).start();}).show();}
 private void installOriginal(){if(selected==null||!selected.isFile())return;try{java.nio.file.Files.copy(selected.toPath(),new File(getFilesDir(),"ready.apk").toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);ready=new File(getFilesDir(),"ready.apk");inspectedPackage=getPackageManager().getPackageArchiveInfo(ready.getAbsolutePath(),0).packageName;install();}catch(Exception e){showStatus("原包準備失敗: "+e.getMessage());}}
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
   showStatus("安裝後自動檢查\n套件: "+inspectedPackage+"\nInstalled by: "+by+"\nRequested by: "+initiated+"\nOriginating: "+src.getOriginatingPackageName()+"\n"+(attributed?"安裝來源欄位符合請求；這不是 Play 商店下載證明。":"安裝來源未符合請求。可按第 6 項重新開啟系統安裝器；Android 可能拒絕來源提示。"));
   retry.setEnabled(ready!=null&&ready.isFile());
  }catch(Exception e){
   if(++checkAttempts<6){checkHandler.postDelayed(this::checkAfterInstall,1000);}
   else{installPending=false;showStatus("自動檢查未取得安裝來源："+e.getClass().getSimpleName()+"。可能取消安裝、套件不可見或系統尚未更新；可手動檢查。");retry.setEnabled(ready!=null&&ready.isFile());}
  }
 }
 private void diagnose(){if(inspectedPackage==null)return;try{
  android.content.pm.InstallSourceInfo src=getPackageManager().getInstallSourceInfo(inspectedPackage);
  showStatus("套件: "+inspectedPackage+"\nRequested by: "+src.getInitiatingPackageName()+"\nInstalled by: "+src.getInstallingPackageName()+"\nOriginating: "+src.getOriginatingPackageName()+"\n以上是系統紀錄，非 Play Store 真實性證明。");
 }catch(Exception e){showStatus("尚未取得安裝來源: "+e.getMessage()+"。Android 11+ 套件可見性也可能限制查詢。");}}
 private void install(){if(ready==null||!ready.isFile())return;if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){showStatus("請先允許本 App 安裝未知應用，再返回按第 3 步");startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));return;}Uri uri=ApkProvider.uri(this);Intent i=new Intent(Intent.ACTION_INSTALL_PACKAGE);i.setData(uri);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);i.setClipData(ClipData.newRawUri("APK",uri));if(sourceHint.isChecked()){i.putExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME,"com.android.vending");i.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE,true);}try{installPending=true;checkAttempts=0;retry.setEnabled(false);startActivity(i);showStatus(sourceHint.isChecked()?"已請求系統安裝器以 Google Play 為安裝來源。完成安裝後請按「檢查已安裝來源」確認系統實際記錄。":"已啟動系統安裝器。完成安裝後可檢查安裝來源。");}catch(Exception e){installPending=false;showStatus("無法啟動系統安裝器: "+e.getMessage());}}
}
