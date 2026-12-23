package tw.owo.cleaninstaller;
import android.content.Context;import android.security.keystore.KeyGenParameterSpec;import android.security.keystore.KeyProperties;
import com.reandroid.apk.ApkModule;
import com.android.apksig.ApkSigner;
import java.io.*;import java.security.*;import java.security.cert.X509Certificate;import java.util.*;
final class ApkTransform {
 private static final String ALIAS="owo-private-signing-key-v1";
 static void transform(Context ctx,File original,File out,String newPackage)throws Exception {
  if(!newPackage.matches("[a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)+"))throw new IllegalArgumentException("無效的包名");
  File unsigned=new File(ctx.getCacheDir(),"unsigned-owo.apk");
  try {
   ApkModule module=ApkModule.loadApkFile(original);
   String old=module.getAndroidManifest().getPackageName();
   if(old.equals(newPackage))throw new IllegalArgumentException("新舊包名相同");
   module.getAndroidManifest().setPackageName(newPackage);
   module.writeApk(unsigned);
   KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
   if(!ks.containsAlias(ALIAS)){
    KeyPairGenerator gen=KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA,"AndroidKeyStore");
    gen.initialize(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY).setKeySize(3072).setDigests(KeyProperties.DIGEST_SHA256,KeyProperties.DIGEST_SHA512).setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1).build());gen.generateKeyPair();
   }
   PrivateKey key=(PrivateKey)ks.getKey(ALIAS,null);
   X509Certificate cert=(X509Certificate)ks.getCertificate(ALIAS);
   ApkSigner.SignerConfig cfg=new ApkSigner.SignerConfig.Builder("OwO",key,Collections.singletonList(cert)).build();
   new ApkSigner.Builder(Collections.singletonList(cfg)).setInputApk(unsigned).setOutputApk(out).setV1SigningEnabled(true).setV2SigningEnabled(true).setV3SigningEnabled(true).build().sign();
  } finally {unsigned.delete();}
 }
}
