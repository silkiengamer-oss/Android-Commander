package app.androidcommander.local;
import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
 static final String PERM="com.termux.permission.RUN_COMMAND";
 static final String ROOT="/data/data/com.termux/files";
 static final String BASE="$HOME/.android-commander-app";
 static final int BG=0xff0c141c, PANEL=0xff15232f, FG=0xffedf5f7, SUB=0xffa6bfc4, ACC=0xff5eead4;
 static final String VERSION="0.9.10-beta";
 LinearLayout page;
 ScrollView scroll;
 TextView setupProgress,setupNext;
 ProgressBar setupBar;
 TextView status;
 interface Action {void run();}
 @Override public void onCreate(Bundle saved){
 super.onCreate(saved);
 if(telemetry().getInt("schema",0)!=6){telemetry().edit().clear().putInt("schema",6).apply();SessionNotice.cancel(this);}
 live=getSharedPreferences("ui",MODE_PRIVATE).getBoolean("livePanel",false);
 if(saved!=null)tab=Math.max(0,Math.min(3,saved.getInt("tab",0)));
 getWindow().setDecorFitsSystemWindows(false);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
 getWindow().getDecorView().setSystemUiVisibility(0);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);
 root.setOnApplyWindowInsetsListener((v,insets)->{
  android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
  v.setPadding(safe.left,safe.top,safe.right,safe.bottom);return insets;
 });
 LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(20),dp(10),dp(20),dp(10));root.addView(bar);
 ImageView logo=new ImageView(this);logo.setImageResource(getResources().getIdentifier("ic_brand","drawable",getPackageName()));logo.setContentDescription("Android Commander");bar.addView(logo,new LinearLayout.LayoutParams(dp(46),dp(46)));
 TextView brand=new TextView(this);brand.setText("Android Commander");brand.setTextColor(FG);brand.setTextSize(19);brand.setTypeface(Typeface.DEFAULT,Typeface.BOLD);brand.setPadding(dp(12),0,0,0);bar.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
 TextView version=new TextView(this);version.setText(VERSION);version.setTextSize(11);version.setTextColor(ACC);version.setTypeface(Typeface.DEFAULT,Typeface.BOLD);bar.addView(version);
 scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(18),dp(6),dp(18),dp(20));scroll.addView(page);
 LinearLayout nav=new LinearLayout(this);nav.setPadding(dp(12),dp(8),dp(12),0);root.addView(nav);setContentView(root);root.requestApplyInsets();
 String[] labels={"Inicio","Preparar","Diagnóstico","Ajustes"};for(int n=0;n<labels.length;n++){final int ix=n;Button b=new Button(this);b.setAllCaps(false);b.setText(tr(labels[n]));b.setTextSize(12);b.setPadding(dp(2),0,dp(2),0);b.setMinWidth(0);b.setMinHeight(dp(48));b.setTextColor(FG);b.setBackground(shape(PANEL,LINE,12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),0);nav.addView(b,p);b.setOnClickListener(v->navigate(ix));tabs[n]=b;}
 render();
 }
 static final int LINE=0xff2b3c47, MUTED=0xff91a6b4, AMBER=0xfff5c778;
 int tab=0; Button[] tabs=new Button[4]; LinearLayout content; TextView batteryStatus;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable shape(int fill,int stroke,int r){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(r));d.setStroke(dp(1),stroke);return d;}
 void render(){page.animate().cancel();page.setAlpha(1f);page.removeAllViews();content=page;status=null;batteryStatus=null;metricsLabel=null;thermalLabel=null;graph=null;checklist=null;noticeLabel=null;setupProgress=null;setupNext=null;setupBar=null;autoUpdateStatus=null;savedUpdateButton=null;connectionAdvice=null;connectionDetails=null;connectionAction=null;connectionRefresh=null;homeTitle=null;homeHint=null;homeFreshness=null;homePrep=null;homeAdb=null;homeRdc=null;homeAction=null;homeStart=null;homeStop=null;homeReconnect=null;homeRefresh=null;screenRate=null;
 for(int i=0;i<tabs.length;i++){tabs[i].setSelected(i==tab);tabs[i].setTextColor(i==tab?BG:MUTED);tabs[i].setBackground(shape(i==tab?ACC:PANEL,i==tab?ACC:LINE,12));}
 if(tab==0)home();else if(tab==1)prepare();else if(tab==2)diagnostics();else preferences();refreshStatus();}
 void navigate(int target){if(tab==target)return;tab=target;render();scroll.scrollTo(0,0);
 if(android.animation.ValueAnimator.areAnimatorsEnabled()){page.setAlpha(0.65f);page.animate().alpha(1f).setDuration(150).start();}
 if(tab!=3)requestProbe(false);
 }
 @Override protected void onSaveInstanceState(Bundle out){out.putInt("tab",tab);super.onSaveInstanceState(out);}
 TextView text(String s,int sz,int c,boolean bold){TextView t=new TextView(this);t.setText(tr(s));t.setTextSize(sz);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(2),1);t.setPadding(0,dp(3),0,dp(7));content.addView(t);return t;}
 void card(String eyebrow,String title,String body){content=page;LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(16),dp(15),dp(16),dp(14));c.setBackground(shape(PANEL,LINE,20));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));page.addView(c,p);content=c;if(!eyebrow.isEmpty())text(eyebrow,11,ACC,true);text(title,21,FG,true);if(!body.isEmpty())text(body,14,MUTED,false);}
 void button(String s,Action a){action(s,a,false);}
 void primary(String s,Action a){action(s,a,true);}
 Button action(String s,Action a,boolean main){Button b=new Button(this);b.setText(tr(s));b.setAllCaps(false);b.setTextColor(main?BG:FG);b.setTextSize(14);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setPadding(dp(14),dp(8),dp(14),dp(8));b.setBackground(shape(main?ACC:0xff24343f,main?ACC:LINE,12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(5),0,dp(3));b.setMinHeight(dp(49));content.addView(b,p);b.setOnClickListener(v->a.run());return b;}
 TextView homeTitle,homeHint,homeFreshness,homePrep,homeAdb,homeRdc,screenRate;
 Button homeAction,homeStart,homeStop,homeReconnect,homeRefresh;
 TextView statusRow(String name){
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(12),dp(10),dp(12),dp(10));row.setBackground(shape(0xff101c26,LINE,12));
  LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.setMargins(0,dp(4),0,dp(4));content.addView(row,rp);
  TextView label=new TextView(this);label.setText(tr(name));label.setTextSize(14);label.setTextColor(FG);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
  TextView value=new TextView(this);value.setTextSize(13);value.setTypeface(Typeface.DEFAULT,Typeface.BOLD);value.setGravity(Gravity.END);value.setPadding(dp(6),0,0,0);row.addView(value,new LinearLayout.LayoutParams(0,-2,1));return value;
 }
 void setLocalState(TextView view,boolean known,boolean ok,String yes,String no){view.setText(tr(known?(ok?yes:no):"Sin verificar"));view.setTextColor(!known?MUTED:ok?ACC:AMBER);}
 void refreshHome(){
  if(homeTitle==null)return;android.content.SharedPreferences p=telemetry();boolean known=probeKnown(p);String out=p.getString("output","");ConnectionHealth.State state=connectionHealth();boolean pending=probePending(p);
  homeTitle.setText(tr(connectionTitle(state)));homeTitle.setTextColor(state==ConnectionHealth.State.READY?ACC:state==ConnectionHealth.State.UNKNOWN?MUTED:AMBER);
  homeHint.setText(tr(connectionHint(state)));
  homeFreshness.setText(probeCaption(p,known,pending));
  setLocalState(homePrep,known,ProbeState.flag(out,"PREP")==1,"Lista","Pendiente");
  setLocalState(homeAdb,known,ProbeState.flag(out,"ADB")==1,"Conectado",ProbeState.flag(out,"ADB_TOOL")==0?"No disponible":ProbeState.flag(out,"ADB_SERVER")==0?"Servidor inaccesible":"Desconectado");
  int sess=ProbeState.session(out);homeRdc.setText(tr(known?sessionLabel(sess):"Sin verificar"));homeRdc.setTextColor(!known?MUTED:sess==2?ACC:sess==0||sess==5?MUTED:AMBER);
  homeAction.setText(tr(homeActionLabel(state)));homeAction.setOnClickListener(v->homeAction(state));
  if(homeRefresh!=null)homeRefresh.setVisibility(state==ConnectionHealth.State.UNKNOWN?View.GONE:View.VISIBLE);
  if(homeStart!=null)homeStart.setVisibility(state==ConnectionHealth.State.ADB_ONLY||state==ConnectionHealth.State.SESSION_FAILED||state==ConnectionHealth.State.STARTING||state==ConnectionHealth.State.STOPPING||known&&ProbeState.flag(out,"RDC")==1?View.GONE:View.VISIBLE);
  if(homeStop!=null)homeStop.setVisibility(state==ConnectionHealth.State.READY||state==ConnectionHealth.State.STARTING?View.GONE:View.VISIBLE);
  if(homeReconnect!=null)homeReconnect.setVisibility(state==ConnectionHealth.State.NO_ADB||state==ConnectionHealth.State.RDC_ONLY||state==ConnectionHealth.State.ADB_SERVER_ERROR?View.GONE:View.VISIBLE);
 }
 String homeActionLabel(ConnectionHealth.State state){switch(state){case NO_TERMUX:case NO_PERMISSION:case NODE_MISSING:case NEED_SETUP:return "Revisar preparación";case ADB_MISSING:return "Reparar solo ADB";case ADB_SERVER_ERROR:case NO_ADB:case RDC_ONLY:return "Reconectar ADB";case ADB_ONLY:case SESSION_FAILED:return "Iniciar Android Commander";case STARTING:return "Cancelar inicio";case READY:return "Detener mi sesión RDC";default:return "Actualizar estado";}}
 void homeAction(ConnectionHealth.State state){switch(state){case NO_TERMUX:case NO_PERMISSION:case NODE_MISSING:case NEED_SETUP:navigate(1);break;case ADB_MISSING:confirmRepairAdb();break;case ADB_SERVER_ERROR:case NO_ADB:case RDC_ONLY:reconnectAdb();break;case ADB_ONLY:case SESSION_FAILED:confirmStart();break;case STARTING:case READY:confirmStop();break;default:requestProbe(true);}}
 void confirmStart(){new AlertDialog.Builder(this).setTitle(tr("Iniciar acceso remoto")).setMessage(tr("Si faltan componentes, se instalarán primero. La cuenta de RDC que autorices podrá ejecutar comandos y controlar tu Android vinculado. ¿Iniciar ahora?")).setPositiveButton(tr("Iniciar"),(d,w)->startCommander()).setNegativeButton(tr("Cancelar"),null).show();}
 void confirmStop(){new AlertDialog.Builder(this).setTitle(tr("Detener mi sesión RDC")).setMessage(tr("Se cancelará el inicio pendiente o se solicitará el cierre de la sesión RDC de esta aplicación. Tu vinculación ADB no se borrará.")).setPositiveButton(tr("Detener"),(d,w)->stopCommander()).setNegativeButton(tr("Cancelar"),null).show();}
 void home(){
 card("","Conexión","");
 homeTitle=text("",24,FG,true);homeHint=text("",14,MUTED,false);
 homePrep=statusRow("Preparación");homeAdb=statusRow("ADB");homeRdc=statusRow("RDC (proceso local)");homeFreshness=text("",12,MUTED,false);
 homeAction=new Button(this);homeAction.setAllCaps(false);homeAction.setTextColor(BG);homeAction.setTextSize(15);homeAction.setTypeface(Typeface.DEFAULT,Typeface.BOLD);homeAction.setBackground(shape(ACC,ACC,12));homeAction.setPadding(dp(12),dp(10),dp(12),dp(10));homeAction.setMinHeight(dp(52));content.addView(homeAction,new LinearLayout.LayoutParams(-1,-2));
 homeRefresh=action("Actualizar estado",()->requestProbe(true),false);liveSwitch();
 card("","Control de sesión","");
 homeStart=action("Iniciar Android Commander",()->confirmStart(),false);
 homeStop=action("Detener mi sesión RDC",()->confirmStop(),false);
 homeReconnect=action("Reconectar ADB",()->reconnectAdb(),false);
 text("La disponibilidad remota debe comprobarse por separado. El acceso remoto nunca se inicia automáticamente.",12,MUTED,false);
 card("","Preparación y ayuda","");
 status=text("",13,ACC,true);batteryStatus=text("",13,AMBER,true);
 button("Abrir guía de preparación",()->navigate(1));button("Estado y recuperación",()->navigate(2));
 button("Gestionar o revocar dispositivos",()->web("https://mcp.desktopcommander.app/"));refreshHome();
 }
 void preferences(){
 card("IDIOMA Y VERSIÓN","Idioma de la interfaz","La interfaz cambia de idioma; los mensajes internos de Termux y RDC conservan su idioma original.");
 button("Cambiar idioma · English",()->changeLanguage());
 button("Comprobar una APK de actualización",()->chooseApk());
 text("Selecciona una APK descargada. Se comprobarán el paquete, la firma y la versión, sin instalarla.",13,MUTED,false);
 onlineSettings();
 notificationCard();
 }
 void prepare(){
 setupChecklist();
 card("PASO 01","Instalación de Termux","Usa una versión oficial de Termux. La configuración de comandos requiere una autorización inicial.");
 button("Instalar / abrir Termux",()->{if(installed())openTermux();else web("https://f-droid.org/packages/com.termux/");});
 button("Autorizar integración con Termux",()->new AlertDialog.Builder(this).setTitle(tr("Autorizar comandos")).setMessage(tr("Se copiará un único comando. Pégalo en Termux y pulsa Intro. Concede RUN_COMMAND solo a aplicaciones de confianza.")).setPositiveButton(tr("Copiar y abrir"),(d,w)->bootstrap()).setNegativeButton(tr("Cancelar"),null).show());
 button("Conceder permiso RUN_COMMAND",()->{if(!installed()){toast("Instala Termux primero");return;}if(checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED){toast("Permiso concedido");return;}requestPermissions(new String[]{PERM},7);});
 button("Permisos de Android Commander",()->settings(getPackageName()));
 status=text("",13,ACC,true);
 card("PASO 02 · IMPORTANTE","Mantén Termux activo","Android puede cerrar Termux en segundo plano y cortar la conexión. Configura estos ajustes antes de continuar.");
 batteryStatus=text("",13,AMBER,true);
 text("1. Batería: selecciona Sin restricciones / No optimizar para Termux.",14,FG,false);
 primary("Abrir optimización de batería",()->systemSettings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
 text("2. Permite la actividad en segundo plano y el inicio automático si tu fabricante ofrece esas opciones.",14,FG,false);
 button("Abrir ajustes de Termux",()->settings("com.termux"));
 text("3. Permite las notificaciones de Termux y pulsa Acquire wakelock en su notificación. El bloqueo puede aumentar el consumo de batería.",14,FG,false);
 button("Abrir notificaciones de Termux",()->{Intent i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);i.putExtra(Settings.EXTRA_APP_PACKAGE,"com.termux");try{startActivity(i);}catch(Exception e){settings("com.termux");}});
 text("4. "+tr(manufacturerTip()),13,MUTED,false);
 text("Los nombres de los menús pueden variar según la versión de Android y del fabricante.",12,MUTED,false);
 text("5. Si Termux no abre desde Android Commander, revisa Mostrar sobre otras aplicaciones para Termux, cuando sea necesario.",13,MUTED,false);
 button("Abrir permisos de superposición",()->systemSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
 text("La app puede comprobar la exclusión de optimización estándar de Android, pero no los controles específicos de cada fabricante.",12,MUTED,false);
 card("PASO 03","Preparación automática","Instala Node.js, ADB y RDC 0.3.4 en un directorio privado independiente. No se inicia el acceso remoto todavía.");
 primary("Preparar automáticamente",()->new AlertDialog.Builder(this).setTitle(tr("Instalar dependencias")).setMessage(tr("Se descargarán las herramientas necesarias en Termux. ¿Continuar?")).setPositiveButton(tr("Preparar"),(d,w)->install()).setNegativeButton(tr("Cancelar"),null).show());
 card("PASO 04","Vincula tu Android","Activa Opciones de desarrollador pulsando siete veces Número de compilación. Enciende la depuración inalámbrica con Wi-Fi activo. La autorización inicial se realiza manualmente.");
 button("Abrir opciones de desarrollador",()->systemSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
 button("Vincular ADB (primera vez)",()->portDialog(true));
 button("Conectar con puerto manual",()->portDialog(false));
 button("Reparar solo ADB",()->confirmRepairAdb());
 button("Reconectar ADB",()->reconnectAdb());
 text("Tras vincular, utiliza el puerto de conexión de la pantalla principal, no el de vinculación. Los códigos no deben compartirse.",13,MUTED,false);
 card("PASO 05 · OPCIONAL","Depuración en un toque","Añade el interruptor de Android a tus ajustes rápidos para activar la depuración sin buscarla cada vez.");
 text("Tu dispositivo: "+android.os.Build.MANUFACTURER+" · Android "+android.os.Build.VERSION.RELEASE,12,ACC,true);
 text("1. Abre Opciones de desarrollador y busca Mosaicos de desarrollador para ajustes rápidos (Quick settings developer tiles).",14,FG,false);
 primary("Abrir opciones de desarrollador",()->systemSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
 text("2. Activa Depuración inalámbrica dentro de ese menú. No es lo mismo que activar la depuración USB.",14,FG,false);
 text("3. Desliza dos veces desde la parte superior. Pulsa Editar, el lápiz o el menú de tres puntos y añade o mueve Depuración inalámbrica a los primeros accesos.",14,FG,false);
 text("En REDMAGIC / nubia, busca el apartado de mosaicos de desarrollador. En Samsung, Pixel, Motorola, Xiaomi y otros, el nombre y la edición del panel pueden variar. Algunos fabricantes no ofrecen el interruptor nativo.",13,MUTED,false);
 text("Si no aparece, puedes añadir nuestro acceso rápido alternativo. Abre las opciones de desarrollador; no activa ADB por sí solo.",13,MUTED,false);
 button("Añadir acceso rápido alternativo",()->addSettingsTile());
 text("Por seguridad, desactiva la depuración inalámbrica cuando termines de usar el control remoto. No necesitas borrar la vinculación.",13,MUTED,false);
 card("PASO 06","Listo para conectar","Vuelve a Inicio y pulsa Iniciar Android Commander. Si RDC solicita verificar la cuenta, completa la autorización en el navegador.");
 primary("Volver a Inicio",()->{tab=0;render();});
 }
 TextView connectionAdvice,connectionDetails;
 Button connectionAction,connectionRefresh;
 ConnectionHealth.State connectionHealth(){
  boolean termux=installed(),permission=termux&&checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED;
  android.content.SharedPreferences p=telemetry();boolean known=probeKnown(p);String out=p.getString("output","");
  return ConnectionHealth.assess(termux,permission,known,ProbeState.flag(out,"PREP"),ProbeState.flag(out,"RDC"),ProbeState.flag(out,"ADB"),ProbeState.flag(out,"ADB_TOOL"),ProbeState.flag(out,"NODE_TOOL"),ProbeState.flag(out,"ADB_SERVER"),ProbeState.session(out));
 }
 String sessionLabel(int state){switch(state){case 1:return "Iniciando";case 2:return "Activo localmente";case 3:return "Deteniendo";case 4:return "Interrumpida";case 5:return "Finalizada";case 6:return "Activo sin supervisor";default:return "Inactivo";}}
 String connectionTitle(ConnectionHealth.State state){
  switch(state){
   case NO_TERMUX:return "Falta Termux";
   case NO_PERMISSION:return "Falta autorización de Termux";
   case UNKNOWN:return "Estado todavía sin comprobar";
   case ADB_MISSING:return "ADB no instalado o no operativo";
   case NODE_MISSING:return "Falta Node.js o npm";
   case ADB_SERVER_ERROR:return "El servidor ADB no responde";
   case NEED_SETUP:return "Preparación pendiente";
   case STARTING:return "Iniciando sesión RDC";
   case STOPPING:return "Cierre RDC solicitado";
   case SESSION_FAILED:return "La sesión RDC se interrumpió";
   case NO_ADB:return "ADB desconectado";
   case RDC_ONLY:return "RDC activo sin conexión ADB";
   case ADB_ONLY:return "ADB conectado; RDC no confirmado";
   default:return "RDC local y ADB activos";
  }
 }
 String connectionHint(ConnectionHealth.State state){
  switch(state){
   case NO_TERMUX:return "Instala Termux desde la guía de preparación.";
   case NO_PERMISSION:return "Revisa la integración y concede RUN_COMMAND si deseas utilizarla.";
   case UNKNOWN:return "Solicita una lectura nueva. Una lectura antigua no confirma una conexión.";
   case ADB_MISSING:return "Repara android-tools sin reinstalar RDC ni borrar la vinculación.";
   case NODE_MISSING:return "Prepara Node.js y RDC desde la guía. Puedes reparar ADB por separado.";
   case ADB_SERVER_ERROR:return "Reintenta la conexión. Si el servidor sigue sin responder, usa Reparar solo ADB.";
   case NEED_SETUP:return "Revisa los componentes y los scripts de esta versión.";
   case NO_ADB:case RDC_ONLY:return "Comprueba Wi-Fi y depuración inalámbrica. Si el puerto correcto falla, vuelve a vincular con los datos actuales.";
   case STARTING:return "Puedes cancelar el inicio mientras se preparan los componentes o se conecta ADB.";
   case STOPPING:return "Espera a que termine el cierre. Actualizar estado comprobará si el proceso sigue activo.";
   case SESSION_FAILED:return "Revisa Termux y vuelve a iniciar manualmente cuando quieras. No se reiniciará por sí solo.";
   case ADB_ONLY:return "Puedes iniciar la sesión RDC desde Inicio. No se iniciará automáticamente.";
   default:return "Los procesos locales responden. La disponibilidad del servidor remoto debe comprobarse por separado.";
  }
 }
 String connectionActionLabel(ConnectionHealth.State state){
  if(ConnectionHealth.diagnosticsPrimaryRefresh(state))return "Actualizar estado";
  switch(state){
   case NO_TERMUX:case NO_PERMISSION:case NODE_MISSING:case NEED_SETUP:return "Revisar preparación";
   case ADB_MISSING:return "Reparar solo ADB";
   case ADB_SERVER_ERROR:case NO_ADB:case RDC_ONLY:return "Reconectar ADB";
   case STARTING:return "Cancelar inicio";
   case ADB_ONLY:case SESSION_FAILED:return "Volver a Inicio";
   default:throw new AssertionError(state);
  }
 }
 void connectionHelp(){
  card("CENTRO DE AYUDA","Estado y recuperación","Detecta el siguiente paso sin borrar datos ni cambiar permisos automáticamente.");
  connectionAdvice=text("",17,ACC,true);connectionDetails=text("",14,FG,false);
  connectionAction=new Button(this);connectionAction.setAllCaps(false);connectionAction.setTextColor(BG);connectionAction.setBackground(shape(ACC,ACC,12));connectionAction.setMinHeight(dp(48));content.addView(connectionAction,new LinearLayout.LayoutParams(-1,-2));
  connectionRefresh=action("Actualizar estado",()->requestProbe(true),false);
  button("Copiar resumen de diagnóstico",()->copyConnectionReport());
  text("El resumen no incluye códigos de vinculación, direcciones IP, credenciales ni registros privados.",12,MUTED,false);
  refreshConnectionHelp();
 }
 void refreshConnectionHelp(){if(connectionAdvice==null||connectionDetails==null||connectionAction==null||connectionRefresh==null)return;ConnectionHealth.State state=connectionHealth();connectionAdvice.setText(tr(connectionTitle(state)));connectionAdvice.setTextColor(state==ConnectionHealth.State.READY?ACC:AMBER);connectionDetails.setText(tr(connectionHint(state))+"\n"+probeCaption(telemetry(),probeKnown(telemetry()),probePending(telemetry())));connectionAction.setText(tr(connectionActionLabel(state)));connectionRefresh.setVisibility(ConnectionHealth.diagnosticsPrimaryRefresh(state)?View.GONE:View.VISIBLE);connectionAction.setOnClickListener(v->{switch(state){case NO_TERMUX:case NO_PERMISSION:case NODE_MISSING:case NEED_SETUP:navigate(1);break;case ADB_MISSING:confirmRepairAdb();break;case ADB_SERVER_ERROR:case NO_ADB:case RDC_ONLY:reconnectAdb();break;case STARTING:confirmStop();break;case ADB_ONLY:case SESSION_FAILED:navigate(0);break;default:requestProbe(true);}});}
 void copyConnectionReport(){
  android.content.SharedPreferences p=telemetry();boolean known=probeKnown(p);String out=p.getString("output","");
  boolean termux=installed(),permission=termux&&checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED,battery=false;
  try{battery=termux&&getSystemService(android.os.PowerManager.class).isIgnoringBatteryOptimizations("com.termux");}catch(Exception ignored){}
  String version=VERSION;try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){}
  String report="Android Commander "+version+"\n"+probeCaption(p,known,probePending(p))+"\nAndroid "+android.os.Build.VERSION.RELEASE+" · "+android.os.Build.MANUFACTURER+" "+android.os.Build.MODEL+"\n"+checkLine("Termux instalado",termux,true)+"\n"+checkLine("Permiso de comandos",permission,true)+"\n"+checkLine("Batería sin optimización (Android)",battery,termux)+"\n"+checkLine("Integración y scripts",ProbeState.flag(out,"PREP")==1,known)+"\n"+checkLine("ADB operativo",ProbeState.flag(out,"ADB_TOOL")==1,known)+"\n"+checkLine("Servidor ADB accesible",ProbeState.flag(out,"ADB_SERVER")==1,known)+"\n"+checkLine("Node.js y npm",ProbeState.flag(out,"NODE_TOOL")==1,known)+"\n"+checkLine("ADB autorizado y conectado",ProbeState.flag(out,"ADB")==1,known)+"\n"+tr("Sesión RDC")+": "+tr(known?sessionLabel(ProbeState.session(out)):"Sin verificar")+"\n"+tr(connectionTitle(connectionHealth()))+"\n"+tr(connectionHint(connectionHealth()));
  ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Android Commander diagnostic",report));toast("Resumen copiado");
 }
 void diagnostics(){
 connectionHelp();
 card("PANEL EN VIVO","Tu dispositivo en cifras","Métricas locales; se actualizan solo mientras esta pantalla está visible si activas el interruptor.");
 metricsLabel=text("",16,FG,true);batteryBar=meter("Batería");ramBar=meter("RAM utilizada");storageBar=meter("Datos utilizados");
 screenRate=text("",14,FG,true);text("Temperatura de batería · últimas 45 muestras",12,MUTED,false);graph=new Sparkline();content.addView(graph,new LinearLayout.LayoutParams(-1,dp(112)));
 thermalLabel=text("Sin lectura ADB reciente",13,MUTED,false);liveSwitch();button("Actualizar ahora",()->{sampleMetrics();requestProbe(true);});sampleMetrics();showProbe();
 card("SISTEMA","Diagnóstico del dispositivo","Consulta la conexión, la resolución y el estado de ADB.");
 primary("Estado y conexión",()->diagnostic("status","Estado"));
 card("GAMING","Rendimiento y temperaturas","Consulta memoria, almacenamiento, batería, sensores térmicos y frecuencia de pantalla. No cambia los ajustes de rendimiento.");
 primary("Diagnóstico gaming",()->diagnostic("gaming","Diagnóstico gaming"));
 text("La frecuencia de pantalla no equivale a los FPS del juego. Los sensores del fabricante pueden requerir comprobaciones adicionales.",13,MUTED,false);
 card("AYUDA","¿No conecta?","Comprueba la depuración inalámbrica, la conexión Wi-Fi y los ajustes de segundo plano. Revisa la notificación de Termux.");
 button("Revisar preparación",()->navigate(1));
 button("Reconectar ADB",()->reconnectAdb());
 button("Reparar solo ADB",()->confirmRepairAdb());
 button("Iniciar RDC sin ADB",()->new AlertDialog.Builder(this).setTitle(tr("Iniciar RDC sin ADB")).setMessage(tr("Modo de recuperación: la cuenta de RDC que autorices tendrá acceso a los archivos y comandos disponibles en Termux. No concede permisos ADB ni permite omitir la vinculación de Android. ¿Iniciar esta sesión?")).setPositiveButton(tr("Iniciar"),(d,w)->startCommander(true)).setNegativeButton(tr("Cancelar"),null).show());
 button("Reparar componentes",()->new AlertDialog.Builder(this).setTitle(tr("Reparar instalación")).setMessage(tr("Comprueba y reinstala los componentes necesarios sin borrar la vinculación ADB ni las credenciales. No inicia RDC.")).setPositiveButton(tr("Reparar"),(d,w)->install()).setNegativeButton(tr("Cancelar"),null).show());
 button("Abrir Termux",()->openTermux());
 }
 void addSettingsTile(){
 if(android.os.Build.VERSION.SDK_INT>=33){
 try{
 android.app.StatusBarManager manager=getSystemService(android.app.StatusBarManager.class);
 manager.requestAddTileService(new ComponentName(this,DebugSettingsTile.class),"Ajustes ADB",android.graphics.drawable.Icon.createWithResource(this,getResources().getIdentifier("ic_tile","drawable",getPackageName())),getMainExecutor(),result->{
 if(result==android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED || result==android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED)toast("Acceso rápido disponible.");
 else toast("No se añadió. Puedes añadir Ajustes ADB desde Editar ajustes rápidos.");});
 }catch(Exception e){toast("Abre el panel de ajustes rápidos, pulsa Editar y añade Ajustes ADB.");}
 }else toast("Abre el panel de ajustes rápidos, pulsa Editar y añade Ajustes ADB.");
 }

 TextView metricsLabel,thermalLabel;
 ProgressBar ramBar,storageBar,batteryBar;
 Sparkline graph;
 boolean visible=false,live=false;
 long sessionWatchUntil=0;
 boolean watchingSession(){int state=ProbeState.session(telemetry().getString("output",""));return android.os.SystemClock.elapsedRealtime()<sessionWatchUntil||probeKnown(telemetry())&&(state==1||state==3);}
 android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 final Runnable ticker=new Runnable(){public void run(){if(!visible)return;if(tab!=3){showProbe();if(tab==0||tab==2){if(live&&tab==2)sampleMetrics();if(live||watchingSession())requestProbe(false);}}else refreshUpdateStatus();handler.postDelayed(this,2000);}};
 android.content.SharedPreferences telemetry(){return getSharedPreferences("telemetry",MODE_PRIVATE);}
 boolean probePending(android.content.SharedPreferences p){return ProbeState.pending(p.getLong("requested",0),p.getLong("completed",0),System.currentTimeMillis());}
 String probeCaption(android.content.SharedPreferences p,boolean known,boolean pending){
  String stamp=known?tr("Última comprobación: ")+java.text.DateFormat.getTimeInstance(java.text.DateFormat.MEDIUM).format(new java.util.Date(p.getLong("received",0))):tr("No hay una comprobación reciente");
  return pending?tr("Consultando Termux…")+" · "+stamp:stamp;
 }
 void requestProbe(boolean manual){
 if(!installed()||checkSelfPermission(PERM)!=PackageManager.PERMISSION_GRANTED){if(manual)toast("Primero autoriza Termux en Preparar.");return;}
 android.content.SharedPreferences p=telemetry();long now=System.currentTimeMillis();
 if(!ProbeState.canRequest(p.getLong("requested",0),p.getLong("completed",0),now,manual)){if(manual)toast("Consultando Termux…");return;}
 String probe;try{probe=asset("adb-common.sh")+"\n"+asset("session-common.sh")+"\n"+asset("probe.sh");}catch(IOException e){if(manual)toast("No se pudieron leer los scripts");return;}
 p.edit().putLong("requested",now).apply();
 Intent i=new Intent("com.termux.RUN_COMMAND");i.setClassName("com.termux","com.termux.app.RunCommandService");
 i.putExtra("com.termux.RUN_COMMAND_PATH",ROOT+"/usr/bin/bash");
 i.putExtra("com.termux.RUN_COMMAND_ARGUMENTS",new String[]{"-lc",probe});
 i.putExtra("com.termux.RUN_COMMAND_WORKDIR",ROOT+"/home");i.putExtra("com.termux.RUN_COMMAND_BACKGROUND",true);
 Intent result=new Intent(this,StatusResultReceiver.class).setAction("app.androidcommander.local.STATUS_RESULT").putExtra("request",now);
 int flags=android.app.PendingIntent.FLAG_ONE_SHOT|(android.os.Build.VERSION.SDK_INT>=31?android.app.PendingIntent.FLAG_MUTABLE:0);
 i.putExtra("com.termux.RUN_COMMAND_PENDING_INTENT",android.app.PendingIntent.getBroadcast(this,(int)(now&0x7fffffff),result,flags));
 try{startService(i);showProbe();}catch(Exception e){invalidateProbe();showProbe();if(manual)toast("No se pudo consultar Termux. Revisa permisos.");}
 }
 void invalidateProbe(){telemetry().edit().remove("requested").remove("completed").remove("received").remove("output").remove("exit").apply();SessionNotice.cancel(this);showProbe();}
 boolean probeKnown(android.content.SharedPreferences p){return installed()&&checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED&&ProbeState.displayable(p.getString("output",""),p.getInt("exit",-1),p.getLong("requested",0),p.getLong("completed",0),p.getLong("received",0),System.currentTimeMillis());}
 void showProbe(){
 refreshChecklist();refreshConnectionHelp();refreshHome();if(thermalLabel==null)return;
 android.content.SharedPreferences p=telemetry();String out=p.getString("output","");boolean valid=probeKnown(p);
 String value=tr("Sin lectura ADB reciente");if(valid){for(String l:out.split("\\n"))if(l.startsWith("THERMAL=")){String x=l.substring(8).trim();value=x.equals("0")?tr("Sin alerta térmica"):(tr("Nivel térmico Android: ")+x);}}
 thermalLabel.setText(value+"\n"+probeCaption(p,valid,probePending(p)));
 }
 void sampleMetrics(){
 if(metricsLabel==null)return;
 Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
 int level=b==null?-1:b.getIntExtra("level",-1),scale=b==null?100:b.getIntExtra("scale",100),temp=b==null?-1000:b.getIntExtra("temperature",-1000);
 int pct=level<0?-1:Math.round(100f*level/Math.max(scale,1));
 android.app.ActivityManager.MemoryInfo m=new android.app.ActivityManager.MemoryInfo();getSystemService(android.app.ActivityManager.class).getMemoryInfo(m);
 int ram=m.totalMem>0?(int)(100*(m.totalMem-m.availMem)/m.totalMem):0;
 android.os.StatFs f=new android.os.StatFs(getFilesDir().getPath());long total=f.getTotalBytes(),free=f.getAvailableBytes();
 int disk=total>0?(int)(100*(total-free)/total):0;
 String t=temp==-1000?tr("No disponible"):String.format(java.util.Locale.getDefault(),"%.1f °C",temp/10f);
 metricsLabel.setText(tr("Batería: ")+(pct<0?"—":pct+" %")+"   ·   "+t+"\nRAM: "+String.format(java.util.Locale.getDefault(),tr("%.1f GiB disponibles"),m.availMem/1073741824d)+tr("\nDatos: ")+String.format(java.util.Locale.getDefault(),tr("%.1f GiB disponibles"),free/1073741824d));
 batteryBar.setProgress(Math.max(0,pct));ramBar.setProgress(ram);storageBar.setProgress(disk);
 if(screenRate!=null){android.view.Display display=getDisplay();screenRate.setText(tr("Frecuencia de pantalla: ")+(display==null?"—":String.format(java.util.Locale.getDefault(),"%.0f Hz",display.getRefreshRate()))+" · "+tr("No son FPS"));}
 if(temp!=-1000&&history.add(android.os.SystemClock.elapsedRealtime(),temp/10f)&&graph!=null)graph.invalidate();
 }
 ProgressBar meter(String label){text(label,12,MUTED,true);ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);p.setMax(100);p.setProgressTintList(android.content.res.ColorStateList.valueOf(ACC));content.addView(p,new LinearLayout.LayoutParams(-1,dp(9)));return p;}
 final MetricHistory history=new MetricHistory(45,1800);
 class Sparkline extends View{
 android.graphics.Paint paint=new android.graphics.Paint(3);
 Sparkline(){super(MainActivity.this);setContentDescription(tr("Historial de temperatura de batería"));}
 @Override protected void onDraw(android.graphics.Canvas c){super.onDraw(c);float left=dp(44),right=getWidth()-dp(8),top=dp(12),bottom=getHeight()-dp(16);if(right<=left||bottom<=top)return;
  if(history.size()==0){paint.setColor(MUTED);paint.setTextSize(dp(12));c.drawText(tr("Sin muestras"),dp(8),getHeight()/2f,paint);return;}
  float min=history.min(),max=history.max();if(max-min<2){float mid=(min+max)/2;min=mid-1;max=mid+1;}
  paint.setTextSize(dp(11));for(int k=0;k<3;k++){float y=top+k*(bottom-top)/2;paint.setColor(LINE);paint.setStrokeWidth(dp(1));c.drawLine(left,y,right,y,paint);paint.setColor(MUTED);c.drawText(String.format(java.util.Locale.getDefault(),"%.1f°",max-k*(max-min)/2),0,y+dp(4),paint);}
  long start=history.time(0),end=history.time(history.size()-1),span=Math.max(1,end-start);paint.setColor(ACC);paint.setStrokeWidth(dp(2));
  float lastX=left,lastY=0;for(int k=0;k<history.size();k++){float x=left+(right-left)*(history.time(k)-start)/span,y=bottom-(history.value(k)-min)*(bottom-top)/(max-min);if(k>0&&history.time(k)-history.time(k-1)<=6000)c.drawLine(lastX,lastY,x,y,paint);c.drawCircle(x,y,dp(2),paint);lastX=x;lastY=y;}
 }
 }
 void liveSwitch(){Switch sw=new Switch(this);sw.setText(tr("Actualizar mientras la app esté visible"));sw.setTextColor(FG);sw.setChecked(live);content.addView(sw);sw.setOnCheckedChangeListener((v,on)->{live=on;getSharedPreferences("ui",MODE_PRIVATE).edit().putBoolean("livePanel",on).apply();if(on){sampleMetrics();requestProbe(true);}});}
 @Override public void onPause(){visible=false;handler.removeCallbacks(ticker);super.onPause();}

 boolean english(){return getSharedPreferences("ui",MODE_PRIVATE).getBoolean("en",false);}
 String tr(String s){if(!english()||s==null)return s;return EnglishStrings.translate(s);}
 TextView checklist;
 void changeLanguage(){getSharedPreferences("ui",MODE_PRIVATE).edit().putBoolean("en",!english()).apply();recreate();}
 void setupChecklist(){
 card("LISTA DE PREPARACIÓN","Comprueba antes de conectar","Los permisos específicos del fabricante se revisan manualmente.");
 setupProgress=text("",15,ACC,true);setupBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);setupBar.setMax(5);setupBar.setProgressTintList(android.content.res.ColorStateList.valueOf(ACC));content.addView(setupBar,new LinearLayout.LayoutParams(-1,dp(9)));setupNext=text("",14,FG,true);
 checklist=text("",14,FG,true);refreshChecklist();button("Ir al siguiente paso",()->nextSetup());button("Actualizar comprobaciones",()->{refreshChecklist();requestProbe(true);});
 }
 String manufacturerTip(){String m=android.os.Build.MANUFACTURER.toLowerCase(java.util.Locale.ROOT),b=android.os.Build.BRAND.toLowerCase(java.util.Locale.ROOT);String id=m+" "+b;
 if(id.contains("nubia")||id.contains("redmagic")||id.contains("zte"))return "REDMAGIC / nubia: busca Gestión de energía, actividad en segundo plano y el candado de aplicaciones recientes, si están disponibles.";
 if(id.contains("xiaomi")||id.contains("redmi")||id.contains("poco"))return "Xiaomi / Redmi / POCO: busca Ahorro de batería de aplicaciones, Sin restricciones y el inicio automático, si están disponibles.";
 if(id.contains("samsung"))return "Samsung: busca Límites de uso en segundo plano y comprueba que Termux no esté en suspensión ni suspensión profunda.";
 if(id.contains("google")||id.contains("pixel"))return "Google Pixel: revisa el uso de batería de Termux y permite la actividad en segundo plano.";
 if(id.contains("motorola")||id.contains("lenovo"))return "Motorola: revisa el uso de batería y las opciones de actividad en segundo plano de Termux.";
 if(id.contains("oppo")||id.contains("realme")||id.contains("oneplus")||id.contains("vivo"))return "OPPO / realme / OnePlus / vivo: busca gestión de batería, actividad en segundo plano e inicio automático, si están disponibles.";
 return "Otros fabricantes: busca Sin restricciones, Gestión de energía o Actividad en segundo plano y el candado de aplicaciones recientes, si existe.";
 }
 void refreshChecklist(){
 if(checklist==null)return;
 boolean termux=installed(),permission=termux&&checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED,battery=false;
 try{battery=termux&&getSystemService(android.os.PowerManager.class).isIgnoringBatteryOptimizations("com.termux");}catch(Exception ignored){}
 android.content.SharedPreferences p=telemetry();String out=p.getString("output","");
 boolean known=probeKnown(p);
 String line=checkLine("Termux instalado",termux,true)+"\n"+checkLine("Permiso de comandos",permission,true)+"\n"+checkLine("Batería sin optimización (Android)",battery,true)+"\n"+checkLine("Integración y scripts",ProbeState.flag(out,"PREP")==1,known)+"\n"+checkLine("ADB autorizado y conectado",ProbeState.flag(out,"ADB")==1,known);
 checklist.setText(line);
 boolean prep=known&&ProbeState.flag(out,"PREP")==1,adb=known&&ProbeState.flag(out,"ADB")==1;int count=(termux?1:0)+(permission?1:0)+(battery?1:0)+(prep?1:0)+(adb?1:0);
 if(setupBar!=null)setupBar.setProgress(count);if(setupProgress!=null)setupProgress.setText(count+" / 5 · "+tr("Comprobaciones correctas"));
 if(setupNext!=null)setupNext.setText(tr("Siguiente paso: ")+tr(!termux?"Instalar Termux":!permission?"Autorizar Termux":!battery?"Revisar batería":!known?"Consultar estado":ProbeState.flag(out,"ADB_TOOL")==0?"Reparar solo ADB":!prep?"Preparar componentes":!adb?"Vincular o conectar ADB":"Volver a Inicio"));
 }
 void nextSetup(){if(!installed()){web("https://f-droid.org/packages/com.termux/");return;}if(checkSelfPermission(PERM)!=PackageManager.PERMISSION_GRANTED){new AlertDialog.Builder(this).setTitle(tr("Autorizar Termux")).setMessage(tr("Primero habilita la integración en Termux y después concede el permiso de comandos desde Android Commander.")).setPositiveButton(tr("Copiar y abrir"),(d,w)->bootstrap()).setNeutralButton(tr("Conceder permiso RUN_COMMAND"),(d,w)->requestPermissions(new String[]{PERM},7)).setNegativeButton(tr("Cancelar"),null).show();return;}boolean battery=false;try{battery=getSystemService(android.os.PowerManager.class).isIgnoringBatteryOptimizations("com.termux");}catch(Exception ignored){}if(!battery){systemSettings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);return;}android.content.SharedPreferences p=telemetry();String out=p.getString("output","");boolean known=probeKnown(p);if(!known){requestProbe(true);return;}if(ProbeState.flag(out,"ADB_TOOL")==0){confirmRepairAdb();return;}if(ProbeState.flag(out,"PREP")!=1){new AlertDialog.Builder(this).setTitle(tr("Instalar dependencias")).setMessage(tr("Se descargarán las herramientas necesarias en Termux. ¿Continuar?")).setPositiveButton(tr("Preparar"),(d,w)->install()).setNegativeButton(tr("Cancelar"),null).show();return;}if(ProbeState.flag(out,"ADB")!=1){new AlertDialog.Builder(this).setTitle(tr("Vincular o conectar ADB")).setMessage(tr("Usa el puerto de conexión si el dispositivo ya está vinculado. Si es la primera vez, vincula ADB desde las opciones de desarrollador.")).setPositiveButton(tr("Conectar con puerto manual"),(d,w)->portDialog(false)).setNeutralButton(tr("Vincular ADB (primera vez)"),(d,w)->portDialog(true)).setNegativeButton(tr("Abrir opciones de desarrollador"),(d,w)->systemSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)).show();return;}tab=0;render();scroll.scrollTo(0,0);}
 String checkLine(String name,boolean ok,boolean known){return (known?(ok?"✓ ":"! "):"– ")+tr(name)+" · "+tr(known?(ok?"Correcto":"Revisar"):"Sin verificar");}
 boolean updateBusy=false,updateDownloading=false,manualRequested=false;
 static final java.util.concurrent.atomic.AtomicBoolean UPDATE_JOB=new java.util.concurrent.atomic.AtomicBoolean(false);
 Button savedUpdateButton;
 boolean beginUpdate(boolean manual){if(!UPDATE_JOB.compareAndSet(false,true)){if(manual)toast("Hay una operación de actualización en curso.");return false;}return true;}
 void finishUpdate(){UPDATE_JOB.set(false);}
 SavedUpdate savedUpdate(String key){
  android.content.SharedPreferences p=updatePrefs();
  if(p.getString(key+"savedUri","").isEmpty())return null;
  SavedUpdate r=new SavedUpdate(p.getString(key+"savedUri",""),p.getString(key+"savedName",""),p.getString(key+"savedDisplay",""),p.getString(key+"savedVersion",""),p.getString(key+"savedHash",""),p.getLong(key+"savedSize",0),p.getLong(key+"savedCode",0),p.getLong(key+"savedAt",0));
  try{android.content.pm.PackageInfo current=getPackageManager().getPackageInfo(getPackageName(),0);return r.validFor(current.versionName,current.getLongVersionCode())?r:null;}catch(Exception e){return null;}
 }
 void rememberSavedUpdate(String key,SavedUpdate r){updatePrefs().edit().putString(key+"savedUri",r.uri).putString(key+"savedName",r.name).putString(key+"savedDisplay",r.displayName).putString(key+"savedVersion",r.version).putString(key+"savedHash",r.digest).putLong(key+"savedSize",r.size).putLong(key+"savedCode",r.versionCode).putLong(key+"savedAt",r.savedAt).apply();}
 void clearSavedUpdate(String key){android.content.SharedPreferences.Editor e=updatePrefs().edit();for(String k:new String[]{"savedUri","savedName","savedDisplay","savedVersion","savedHash","savedSize","savedCode","savedAt"})e.remove(key+k);e.apply();}
 String downloadDisplayName(Uri uri,String fallback){try(android.database.Cursor c=getContentResolver().query(uri,new String[]{android.provider.MediaStore.MediaColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst()){String name=c.getString(0);if(SavedUpdate.safeName(name))return name;}}catch(Exception ignored){}return fallback;}
 void openDownloads(){try{startActivity(new Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS));}catch(Exception e){toast("Abre Descargas desde tu gestor de archivos.");}}
 void showSavedDialog(SavedUpdate r){if(isFinishing()||isDestroyed()||!visible)return;new AlertDialog.Builder(this).setTitle(tr("Actualización verificada")).setMessage(r.displayName+"\n\n"+tr("APK guardada en Descargas/Android Commander. Ábrela con el instalador de Android para actualizar.")).setPositiveButton(tr("Abrir Descargas"),(d,w)->openDownloads()).setNegativeButton(tr("Cerrar"),null).show();}

 TextView autoUpdateStatus;
 ReleasePolicy.Asset pendingUpdate;
 String pendingRepo;
 boolean pendingManual;
 android.content.SharedPreferences updatePrefs(){return getSharedPreferences("updates",MODE_PRIVATE);}
 boolean autoUpdates(){return getSharedPreferences("ui",MODE_PRIVATE).getBoolean("autoUpdates",true);}
 String updateKey(String repo){String version;try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception e){version=VERSION;}return repo+"|"+version+"|";}
 void refreshUpdateStatus(){if(autoUpdateStatus==null)return;String key=updateKey(updateRepo());long last=updatePrefs().getLong(key+"success",0);String available=updatePrefs().getString(key+"available","");SavedUpdate saved=savedUpdate(key);String line=tr("Última comprobación: ")+(last>0?java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(last)):tr("Sin comprobaciones"));if(!available.isEmpty())line+="\n"+tr("Actualización disponible: ")+available;if(saved!=null)line+="\n"+tr("Descarga guardada: ")+saved.displayName;if(updateBusy)line+="\n"+tr(updateDownloading?"Descargando y verificando…":"Buscando actualizaciones…");else if(UPDATE_JOB.get())line+="\n"+tr("Hay una operación de actualización en curso.");if(!line.contentEquals(autoUpdateStatus.getText()))autoUpdateStatus.setText(line);if(savedUpdateButton!=null)savedUpdateButton.setVisibility(saved==null?View.GONE:View.VISIBLE);}
 void maybeAutoCheck(){if(!visible||!autoUpdates())return;String key=updateKey(updateRepo());if(AutoUpdatePolicy.due(updatePrefs().getLong(key+"attempt",0),updatePrefs().getLong(key+"success",0),System.currentTimeMillis()))onlineCheck(false);}
 void showPendingUpdate(){if(pendingUpdate==null||!visible||isFinishing()||isDestroyed())return;ReleasePolicy.Asset r=pendingUpdate;String repo=pendingRepo;boolean manual=pendingManual;pendingUpdate=null;if(!repo.equals(updateRepo())||(!manual&&!autoUpdates()))return;String key=updateKey(repo),id=r.tag+"|"+r.name;if(!manual&&id.equals(updatePrefs().getString(key+"notified","")))return;
 AlertDialog d=new AlertDialog.Builder(this).setTitle(tr("Nueva actualización disponible")).setMessage(r.tag+"\n"+r.name+"\n\n"+tr("¿Descargar y verificar la APK?")).setPositiveButton(tr("Descargar"),(a,w)->{if(repo.equals(updateRepo()))downloadUpdate(r);}).setNegativeButton(tr("Más tarde"),null).create();d.show();updatePrefs().edit().putString(key+"notified",id).apply();}
 String updateRepo(){String repo=getSharedPreferences("ui",MODE_PRIVATE).getString("updateRepo","").trim();return repo.isEmpty()?OnlineUpdates.DEFAULT_REPO:repo;}
 void onlineSettings(){
 card("ACTUALIZACIONES","Canal de distribución","El canal oficial está configurado. Puedes cambiarlo por otro repositorio público de confianza.");
 Switch auto=new Switch(this);auto.setText(tr("Buscar actualizaciones automáticamente"));auto.setTextColor(FG);auto.setChecked(autoUpdates());content.addView(auto);auto.setOnCheckedChangeListener((v,on)->{getSharedPreferences("ui",MODE_PRIVATE).edit().putBoolean("autoUpdates",on).apply();if(on){String key=updateKey(updateRepo());updatePrefs().edit().remove(key+"attempt").remove(key+"success").apply();maybeAutoCheck();}refreshUpdateStatus();});
 text("Al abrir la aplicación se consulta GitHub como máximo una vez al día; si falla, se reintenta después de una hora. No se descargan ni instalan APK sin tu aprobación.",13,MUTED,false);
 autoUpdateStatus=text("",13,ACC,true);refreshUpdateStatus();
 String repo=updateRepo();
 text(repo,13,MUTED,true);
 if(!repo.equals(OnlineUpdates.DEFAULT_REPO))button("Restablecer canal oficial",()->{getSharedPreferences("ui",MODE_PRIVATE).edit().remove("updateRepo").apply();render();maybeAutoCheck();});
 button("Configurar repositorio",()->{
 EditText e=new EditText(this);e.setSingleLine(true);e.setHint("owner/repository");e.setText(repo);
 new AlertDialog.Builder(this).setTitle(tr("Configurar repositorio")).setMessage(tr("Escribe propietario/repositorio o deja el campo vacío para usar el canal oficial.")).setView(e).setPositiveButton(tr("Guardar"),(d,w)->{String value=e.getText().toString().trim();if(!value.isEmpty()&&!OnlineUpdates.repoValid(value)){toast("Repositorio no válido");return;}getSharedPreferences("ui",MODE_PRIVATE).edit().putString("updateRepo",value).apply();render();maybeAutoCheck();}).setNegativeButton(tr("Cancelar"),null).show();
 });
 primary("Buscar actualización en Internet",()->onlineCheck(true));
 savedUpdateButton=action("Comprobar descarga guardada",()->recheckSavedUpdate(),false);refreshUpdateStatus();
 button("Ver publicaciones en GitHub",()->web("https://github.com/"+updateRepo()+"/releases"));
 text("Las instalaciones beta reciben versiones beta y estables. Las versiones estables solo reciben actualizaciones estables.",13,MUTED,false);
 text("La descarga se realiza solo con tu aprobación. Antes de guardarla se comprueba el paquete, la firma y la versión. Android solicita la instalación manual.",13,MUTED,false);
 }
 void onlineCheck(boolean manual){
 String repo=updateRepo();if(!OnlineUpdates.repoValid(repo)){if(manual)toast("Configura primero un repositorio público.");return;}
 if(updateBusy){if(manual){if(!updateDownloading)manualRequested=true;toast(updateDownloading?"Descargando y verificando…":"Buscando actualizaciones…");}return;}if(!beginUpdate(manual))return;updateBusy=true;manualRequested=manual;
 String key=updateKey(repo);updatePrefs().edit().putLong(key+"attempt",System.currentTimeMillis()).apply();refreshUpdateStatus();if(manual)toast("Buscando actualizaciones…");
 new Thread(()->{ReleasePolicy.Asset found=null;boolean success=false;try{String current=getPackageManager().getPackageInfo(getPackageName(),0).versionName;found=OnlineUpdates.find(repo,current);success=true;}catch(Exception ignored){}finally{finishUpdate();}
 final ReleasePolicy.Asset r=found;final boolean ok=success;
 runOnUiThread(()->{boolean wasManual=manualRequested;updateBusy=false;manualRequested=false;if(isFinishing()||isDestroyed())return;
 if(!repo.equals(updateRepo())){refreshUpdateStatus();maybeAutoCheck();return;}
 if(!ok){refreshUpdateStatus();if(wasManual)toast("No se pudo consultar GitHub. Revisa la conexión y el repositorio.");return;}
 if(!wasManual&&!autoUpdates()){refreshUpdateStatus();return;}
 android.content.SharedPreferences.Editor edit=updatePrefs().edit().putLong(key+"success",System.currentTimeMillis()).putString(key+"available",r==null?"":r.name);edit.apply();refreshUpdateStatus();
 if(r==null){if(wasManual)toast("No hay una versión más reciente disponible.");return;}
 pendingUpdate=r;pendingRepo=repo;pendingManual=wasManual;showPendingUpdate();});}).start();
 }
 void downloadUpdate(ReleasePolicy.Asset r){if(updateBusy||!beginUpdate(true))return;updateBusy=true;updateDownloading=true;refreshUpdateStatus();toast("Descargando y verificando…");
 final String key=updateKey(updateRepo());
 new Thread(()->{File tmp=null;SavedUpdate result=null;String error=null;try{tmp=OnlineUpdates.download(this,r);android.content.pm.PackageInfo info=OnlineUpdates.verify(this,tmp);
 android.content.pm.PackageInfo installedInfo=getPackageManager().getPackageInfo(getPackageName(),0);
 if(!ReleasePolicy.actualVersionMatches(r.version,info.versionName,installedInfo.versionName,info.getLongVersionCode(),installedInfo.getLongVersionCode()))throw new SecurityException("Version mismatch");
 String localDigest;try(InputStream in=new FileInputStream(tmp)){localDigest=ReleasePolicy.sha256(in);}
 android.content.ContentValues v=new android.content.ContentValues();v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,r.name);v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"application/vnd.android.package-archive");v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,"Download/Android Commander");v.put(android.provider.MediaStore.MediaColumns.IS_PENDING,1);
 Uri dst=getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);if(dst==null)throw new IOException();
 try{try(InputStream in=new FileInputStream(tmp);OutputStream out=getContentResolver().openOutputStream(dst)){if(out==null)throw new IOException();if(OnlineUpdates.copy(in,out,OnlineUpdates.LIMIT)!=r.size)throw new IOException("Copy size mismatch");}
 // Re-read the saved bytes before exposing the download. The user can later re-check it.
 try(InputStream saved=getContentResolver().openInputStream(dst)){if(saved==null||!ReleasePolicy.digestMatches(saved,localDigest))throw new SecurityException("Saved digest mismatch");}
 v.clear();v.put(android.provider.MediaStore.MediaColumns.IS_PENDING,0);if(getContentResolver().update(dst,v,null,null)!=1)throw new IOException("Could not finalize download");}catch(Exception ex){getContentResolver().delete(dst,null,null);throw ex;}
 result=new SavedUpdate(dst.toString(),r.name,downloadDisplayName(dst,r.name),info.versionName,localDigest,r.size,info.getLongVersionCode(),System.currentTimeMillis());
 if(result.validFor(installedInfo.versionName,installedInfo.getLongVersionCode()))rememberSavedUpdate(key,result);
 }catch(SecurityException ex){error="La APK no supera la comprobación de seguridad.";}
 catch(Exception ex){error="No se pudo descargar o verificar la APK.";}
 finally{if(tmp!=null)tmp.delete();finishUpdate();}
 final SavedUpdate saved=result;final String message=error;runOnUiThread(()->{updateBusy=false;updateDownloading=false;refreshUpdateStatus();if(isFinishing()||isDestroyed())return;if(message!=null)toast(message);else if(saved!=null)showSavedDialog(saved);});}).start();
 }
 void recheckSavedUpdate(){
 String key=updateKey(updateRepo());SavedUpdate receipt=savedUpdate(key);if(receipt==null){toast("No hay una descarga guardada para este canal.");return;}
 if(updateBusy||!beginUpdate(true))return;updateBusy=true;updateDownloading=true;refreshUpdateStatus();toast("Comprobando APK…");
 new Thread(()->{File tmp=null;SavedUpdate result=null;String error=null;try{
 Uri uri=Uri.parse(receipt.uri);tmp=File.createTempFile("ac-recheck-",".apk",getCacheDir());
 try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(tmp)){if(in==null)throw new IOException();if(OnlineUpdates.copy(in,out,OnlineUpdates.LIMIT)!=receipt.size)throw new SecurityException("Saved size changed");}
 try(InputStream in=new FileInputStream(tmp)){if(!ReleasePolicy.digestMatches(in,receipt.digest))throw new SecurityException("Saved digest changed");}
 android.content.pm.PackageInfo info=OnlineUpdates.verify(this,tmp),current=getPackageManager().getPackageInfo(getPackageName(),0);
 if(info.getLongVersionCode()!=receipt.versionCode||!ReleasePolicy.actualVersionMatches(receipt.version,info.versionName,current.versionName,info.getLongVersionCode(),current.getLongVersionCode()))throw new SecurityException("Saved version changed");
 result=new SavedUpdate(receipt.uri,receipt.name,downloadDisplayName(uri,receipt.displayName),receipt.version,receipt.digest,receipt.size,receipt.versionCode,receipt.savedAt);rememberSavedUpdate(key,result);
 }catch(SecurityException|FileNotFoundException e){clearSavedUpdate(key);error="La descarga guardada ha cambiado o ya no es compatible. Vuelve a descargarla.";}
 catch(Exception e){error="No se pudo leer la descarga guardada. Comprueba Descargas o vuelve a descargarla.";}
 finally{if(tmp!=null)tmp.delete();finishUpdate();}
 final SavedUpdate saved=result;final String message=error;runOnUiThread(()->{updateBusy=false;updateDownloading=false;refreshUpdateStatus();if(isFinishing()||isDestroyed())return;if(message!=null)toast(message);else if(saved!=null)showSavedDialog(saved);});}).start();
 }

 void chooseApk(){try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/vnd.android.package-archive");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,80);}catch(Exception e){toast("No se pudo abrir el selector de archivos.");}}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req!=80||result!=RESULT_OK||data==null||data.getData()==null)return;
 Uri uri=data.getData();toast("Comprobando APK…");new Thread(()->checkApk(uri)).start();}
 void checkApk(Uri uri){
 File tmp=null;String title="No es una actualización compatible",msg="No se pudo comprobar el archivo.";
 try{
 tmp=File.createTempFile("update-check-",".apk",getCacheDir());
 try(InputStream in=getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(tmp)){if(in==null)throw new IOException();byte[] buf=new byte[32768];long size=0;int n;while((n=in.read(buf))!=-1){size+=n;if(size>100*1024*1024)throw new IOException();out.write(buf,0,n);}}
 int flags=PackageManager.GET_SIGNING_CERTIFICATES;
 android.content.pm.PackageInfo candidate=getPackageManager().getPackageArchiveInfo(tmp.getPath(),flags),current=getPackageManager().getPackageInfo(getPackageName(),flags);
 if(candidate!=null){
 if(!getPackageName().equals(candidate.packageName)||candidate.signingInfo==null||current.signingInfo==null||!sameSigners(candidate.signingInfo.getApkContentsSigners(),current.signingInfo.getApkContentsSigners()))msg="Paquete diferente o firma no coincidente.";
 else if(candidate.getLongVersionCode()<=current.getLongVersionCode())msg="La versión no es más reciente.";
 else{title="APK válida para actualizar";msg=tr("Versión seleccionada: ")+candidate.versionName+"\n\n"+tr("Firma compatible. Puedes instalarla desde Descargas con el instalador de Android.");}
 }
 }catch(Exception ignored){}finally{if(tmp!=null)tmp.delete();}
 final String t=tr(title),m=tr(msg);runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle(t).setMessage(m).setPositiveButton(tr("Cerrar"),null).show();});
 }
 boolean sameSigners(android.content.pm.Signature[] a,android.content.pm.Signature[] b){return a!=null&&b!=null&&a.length>0&&new java.util.HashSet<>(java.util.Arrays.asList(a)).equals(new java.util.HashSet<>(java.util.Arrays.asList(b)));}

 TextView noticeLabel;
 void notificationCard(){
 card("NOTIFICACIONES","Estado de conexión","Muestra la última comprobación de RDC y ADB. El aviso caduca a los 90 segundos si no hay una lectura nueva. Termux conserva su propia notificación durante la sesión.");
 noticeLabel=text("",13,MUTED,true);
 Switch sw=new Switch(this);sw.setText(tr("Mostrar avisos de conexión"));sw.setTextColor(FG);sw.setChecked(SessionNotice.enabled(this));content.addView(sw);
 sw.setOnCheckedChangeListener((v,on)->{getSharedPreferences("ui",MODE_PRIVATE).edit().putBoolean("connectionNotice",on).apply();if(on){ensureNoticePermission();refreshNoticeFromCache();requestProbe(true);}else SessionNotice.cancel(this);refreshNoticeLabel();});
 button("Ajustes de notificaciones",()->{Intent i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);i.putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName());try{startActivity(i);}catch(Exception e){settings(getPackageName());}});
 refreshNoticeLabel();
 }
 void ensureNoticePermission(){if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},71);}
 void refreshNoticeFromCache(){android.content.SharedPreferences p=telemetry();if(!probeKnown(p)){SessionNotice.cancel(this);return;}SessionNotice.update(this,p.getString("output",""),p.getInt("exit",-1),p.getLong("received",0));}
 void refreshNoticeLabel(){if(noticeLabel!=null)noticeLabel.setText(tr(!SessionNotice.enabled(this)?"Avisos desactivados":SessionNotice.allowed(this)?"Avisos habilitados":"Falta permiso de notificaciones"));}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);if("app.androidcommander.local.OPEN_CONTROLS".equals(i.getAction())){tab=0;render();requestProbe(false);}}

 void systemSettings(String action){try{startActivity(new Intent(action));}catch(Exception e){settings("com.termux");}}
 void refreshStatus(){
 if(status!=null)status.setText(tr(!installed()?"Termux no instalado":checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED?"Termux detectado · RUN_COMMAND concedido":"Termux detectado · falta permiso"));
 if(batteryStatus!=null){boolean ok=false;try{ok=((android.os.PowerManager)getSystemService(POWER_SERVICE)).isIgnoringBatteryOptimizations("com.termux");}catch(Exception e){}
 batteryStatus.setText(tr(!installed()?"Instala Termux para comprobar la batería":ok?"Batería: exclusión estándar activa":"Batería: revisa la optimización de Termux"));batteryStatus.setTextColor(ok?ACC:AMBER);}
 }

 boolean installed(){try{getPackageManager().getPackageInfo("com.termux",0);return true;}catch(Exception e){return false;}}
 @Override public void onResume(){super.onResume();visible=true;refreshStatus();refreshNoticeLabel();showProbe();sampleMetrics();handler.removeCallbacks(ticker);handler.post(ticker);if(tab==0||tab==1||tab==2)requestProbe(false);showPendingUpdate();maybeAutoCheck(); }
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==71){refreshNoticeLabel();refreshNoticeFromCache();if(SessionNotice.allowed(this))requestProbe(false);}if(r==7 && g.length>0 && g[0]!=PackageManager.PERMISSION_GRANTED)toast("Concede el permiso desde los ajustes de la aplicación.");}
 void toast(String s){Toast.makeText(this,tr(s),Toast.LENGTH_LONG).show();}
 void web(String s){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(s)));}catch(Exception e){toast("No se pudo abrir el enlace");}}
 void settings(String p){startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+p)));}
 void openTermux(){Intent i=getPackageManager().getLaunchIntentForPackage("com.termux");if(i==null){toast("Abre Termux manualmente");return;}startActivity(i);}
 void bootstrap(){if(!installed()){toast("Instala Termux primero");return;}
 String cmd="mkdir -p ~/.termux; touch ~/.termux/termux.properties; cp -n ~/.termux/termux.properties ~/.termux/termux.properties.ac-backup; sed -i '/^[[:space:]]*allow-external-apps[[:space:]]*=/d' ~/.termux/termux.properties; printf '\\nallow-external-apps = true\\n' >> ~/.termux/termux.properties; termux-reload-settings; echo 'Android Commander: integración habilitada'";
 ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Configuración Termux",cmd));openTermux();toast("Mantén pulsado en Termux, pega y pulsa Intro.");}
 String asset(String name)throws IOException{try(InputStream in=getAssets().open(name);ByteArrayOutputStream o=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)o.write(b,0,n);return o.toString("UTF-8");}}
 String preparationCommand(String mode) throws IOException {
 StringBuilder b=new StringBuilder("set -e\numask 077\nmkdir -p "+BASE+"\n");
 for(String name:new String[]{"start.sh","stop.sh","find-port.js","reconnect.sh","toolkit.sh","setup.sh","adb-common.sh","session-common.sh","probe.sh"}){
 b.append("tmp=$(mktemp ").append(BASE).append("/").append(name).append(".XXXXXX)\ncat > \"$tmp\" <<'AC_ASSET_END'\n").append(asset(name)).append("\nAC_ASSET_END\nchmod 700 \"$tmp\"\nmv -f \"$tmp\" ").append(BASE).append("/").append(name).append("\n");
 }
 b.append("bash "+BASE+"/setup.sh").append(mode.isEmpty()?"":" "+mode);
 return b.toString();
 }
 void install(){prepareMode("","Preparación inicial");}
 void prepareMode(String mode,String label){try{run("(\n"+preparationCommand(mode)+"\n)",label);}catch(IOException e){toast("No se pudieron leer los scripts");}}
 void confirmRepairAdb(){new AlertDialog.Builder(this).setTitle(tr("Reparar solo ADB")).setMessage(tr("Revisa android-tools y los scripts de conexión. Puede descargar componentes; no reinstala RDC ni elimina tus claves ADB.")).setPositiveButton(tr("Reparar"),(d,w)->prepareMode("--adb-only","Reparar solo ADB")).setNegativeButton(tr("Cancelar"),null).show();}
 String ensurePreparation(String mode) throws IOException {
 String check="[ -r "+BASE+"/start.sh ] && [ -r "+BASE+"/reconnect.sh ] && [ -r "+BASE+"/adb-common.sh ] && [ -r "+BASE+"/session-common.sh ] && command -v flock >/dev/null";
 if(!mode.equals("--without-adb"))check+=" && [ -f "+BASE+"/ready-adb-v6 ] && command -v adb >/dev/null && timeout 3 adb version >/dev/null 2>&1";
 if(!mode.equals("--adb-only"))check+=" && [ -f "+BASE+"/ready-rdc-v6 ] && command -v node >/dev/null && command -v npm >/dev/null && [ -r "+BASE+"/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js ]";
 return "if ! ( "+check+" ); then\n  (\n"+preparationCommand(mode)+"\n  ) || exit 1\nfi\n";
 }
 void startCommander(){startCommander(false);}
 void startCommander(boolean recovery){try{
 String token=java.util.UUID.randomUUID().toString();
 String command=asset("session-common.sh")+"\numask 077\ntoken="+token+"\nrequest_open \"$token\" \"$BASHPID\" || exit 1\ntrap 'request_close \"$token\"' EXIT\n"+ensurePreparation(recovery?"--without-adb":"")+"request_live \"$token\" || { echo 'Inicio cancelado.'; exit 0; }\nbash "+BASE+"/start.sh --request "+token+(recovery?" --without-adb":"");
 run(command,"Iniciar Android Commander");
 }catch(IOException e){toast("No se pudieron leer los scripts");}}
 void reconnectAdb(){connectAdb(0);}
 void connectAdb(int port){try{run(ensurePreparation("--adb-only")+"bash "+BASE+"/reconnect.sh"+(port>0?" --port "+port:""),"Reconectar ADB");}catch(IOException e){toast("No se pudieron leer los scripts");}}
 void stopCommander(){try{run(asset("session-common.sh")+"\n"+asset("stop.sh"),"Detener Android Commander");}catch(IOException e){toast("No se pudieron leer los scripts");}}
 void diagnostic(String action,String label){try{run(ensurePreparation("--adb-only")+"bash "+BASE+"/toolkit.sh "+action,label);}catch(IOException e){toast("No se pudieron leer los scripts");}}
 void portDialog(boolean pair){
 EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);e.setHint("12345 / 192.168.1.2:12345");
 AlertDialog dialog=new AlertDialog.Builder(this).setTitle(tr(pair?"Vincular ADB":"Conectar ADB")).setMessage(tr(pair?"Abre el diálogo de vinculación en Android. Introduce el puerto que va después de los dos puntos de la dirección IP, NO el código de seis cifras. Mantén ese diálogo abierto y escribe el código solo cuando Termux lo pida.":"Introduce el puerto de la pantalla principal de depuración inalámbrica, no el del diálogo de vinculación.")).setView(e).setPositiveButton(tr("Continuar"),null).setNegativeButton(tr("Cancelar"),null).create();
 dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String input=e.getText().toString().trim();int port=AdbPort.parse(input);if(port<0){e.setError(tr(AdbPort.looksLikeCode(input)?"Eso parece el código de vinculación, no el puerto.":"Puerto no válido. Usa un número del 1 al 65535 o una dirección IP con puerto."));return;}
 if(!installed()){toast("Instala Termux primero");return;}if(checkSelfPermission(PERM)!=PackageManager.PERMISSION_GRANTED){toast("Concede RUN_COMMAND primero");return;}
 dialog.dismiss();if(pair)run("if command -v adb >/dev/null && timeout 3 adb version >/dev/null 2>&1; then adb pair 127.0.0.1:"+port+"; else echo 'ADB no instalado o no operativo. Usa Reparar solo ADB antes de abrir un nuevo diálogo de vinculación.'; false; fi","Vinculación ADB");else connectAdb(port);});
 }
 void run(String cmd,String label){if(!installed()){toast("Instala Termux primero");return;}if(checkSelfPermission(PERM)!=PackageManager.PERMISSION_GRANTED){toast("Concede RUN_COMMAND primero");return;}
 Intent i=new Intent("com.termux.RUN_COMMAND");i.setClassName("com.termux","com.termux.app.RunCommandService");
 i.putExtra("com.termux.RUN_COMMAND_PATH",ROOT+"/usr/bin/bash");i.putExtra("com.termux.RUN_COMMAND_ARGUMENTS",new String[]{"-lc","(\n"+cmd+"\n)\nr=$?; echo; echo \"Resultado: $r\"; read -r -p 'Pulsa Intro para cerrar.' _; exit \"$r\""});
 i.putExtra("com.termux.RUN_COMMAND_WORKDIR",ROOT+"/home");i.putExtra("com.termux.RUN_COMMAND_BACKGROUND",false);i.putExtra("com.termux.RUN_COMMAND_SESSION_ACTION","0");i.putExtra("com.termux.RUN_COMMAND_COMMAND_LABEL",label);
 try{startService(i);if(label.equals("Iniciar Android Commander")||label.equals("Detener Android Commander"))sessionWatchUntil=android.os.SystemClock.elapsedRealtime()+90000;invalidateProbe();toast("Orden enviada a Termux. Revisa su notificación si no se abre.");}catch(Exception ex){toast("Termux no aceptó la orden. Revisa los permisos y la integración.");}}
}
