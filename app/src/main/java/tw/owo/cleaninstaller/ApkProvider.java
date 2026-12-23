package tw.owo.cleaninstaller;
import android.content.*;import android.database.*;import android.net.Uri;import android.os.ParcelFileDescriptor;import android.provider.OpenableColumns;import java.io.*;
public class ApkProvider extends ContentProvider {
 static Uri uri(Context c){return Uri.parse("content://"+c.getPackageName()+".files/ready.apk");}
 @Override public boolean onCreate(){return true;}
 private File file(Uri u) throws FileNotFoundException {if(!uri(getContext()).equals(u))throw new FileNotFoundException();return new File(getContext().getFilesDir(),"ready.apk");}
 @Override public String getType(Uri u){return "application/vnd.android.package-archive";}
 @Override public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new FileNotFoundException();return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.MODE_READ_ONLY);}
 @Override public Cursor query(Uri u,String[] projection,String sel,String[] args,String order){try{File f=file(u);String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor c=new MatrixCursor(cols);Object[] row=new Object[cols.length];for(int i=0;i<cols.length;i++){if(cols[i].equals(OpenableColumns.DISPLAY_NAME))row[i]="ready.apk";if(cols[i].equals(OpenableColumns.SIZE))row[i]=f.length();}c.addRow(row);return c;}catch(Exception e){return null;}}
 @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
 @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
