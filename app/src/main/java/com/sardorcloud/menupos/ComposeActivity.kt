package com.sardorcloud.menupos
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

import android.content.Intent
import java.util.UUID
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
class ComposeActivity: MainActivity(){
 private var page by mutableStateOf("tables")
 private var rev by mutableIntStateOf(0)
 private var period by mutableIntStateOf(1)
 private var installed=false
 private fun refresh(){rev++}
 private fun entries()=(0 until menu.length()).map{menu.getJSONObject(it)}
 override fun tables(){page="tables";refresh();if(!installed){installed=true;setContent{Content()}}}
 override fun screen(manage:Boolean){page=if(manage)"menu" else "order";refresh()}
 override fun checkout(){page="checkout";refresh()}
 override fun reports(){page="reports";refresh()}
 private fun adjust(id:String,d:Int){val j=entries().firstOrNull{it.optString("id")==id}?:return;if(j.optLong("price")<=0){page="menu";return};val n=((basket[id]?:0)+d).coerceAtLeast(0);if(n==0)basket.remove(id) else basket[id]=n;saveTables();refresh()}
 private fun pay(){for(j in entries())repeat(basket[j.optString("id")]?:0){val s=obj(j.optString("id"),j.optString("name"),j.optString("cat"),j.optLong("price"));s.put("date",today());s.put("table",activeTable);sales.put(s)};basket.clear();save();saveTables();tables()}
 private fun backup(export:Boolean){val i=Intent(if(export)Intent.ACTION_CREATE_DOCUMENT else Intent.ACTION_OPEN_DOCUMENT).setType("application/json");if(export)i.putExtra(Intent.EXTRA_TITLE,"MenuPOS-backup.json");startActivityForResult(i,if(export)10 else 11)}
 @Composable private fun Content(){
 val data=remember(rev){entries().map{DishUi(it.optString("id"),it.optString("name"),it.optString("cat"),money(it.optLong("price")),basket[it.optString("id")]?:0)}}
 MaterialTheme(colorScheme=lightColorScheme(primary=androidx.compose.ui.graphics.Color(0xFF365C50),onPrimary=androidx.compose.ui.graphics.Color.White,primaryContainer=androidx.compose.ui.graphics.Color(0xFFDCE5DF),onPrimaryContainer=androidx.compose.ui.graphics.Color(0xFF25332E),secondary=androidx.compose.ui.graphics.Color(0xFF52665D),secondaryContainer=androidx.compose.ui.graphics.Color(0xFFE1E7E2),background=androidx.compose.ui.graphics.Color(0xFFF2F3F0),surface=androidx.compose.ui.graphics.Color(0xFFF2F3F0),surfaceVariant=androidx.compose.ui.graphics.Color(0xFFE1E7E2),onSurface=androidx.compose.ui.graphics.Color(0xFF25332E),onBackground=androidx.compose.ui.graphics.Color(0xFF25332E),surfaceContainer=Color(0xFFE8ECE8),surfaceContainerHigh=Color(0xFFE1E7E2),surfaceContainerHighest=Color(0xFFDCE5DF),surfaceContainerLow=Color.White,surfaceContainerLowest=Color.White,outline=Color(0xFF788B80),outlineVariant=Color(0xFFCBD5CE),onSurfaceVariant=Color(0xFF52665D))){Scaffold(bottomBar={NavigationBar(containerColor=Color(0xFF253E35),tonalElevation=0.dp){listOf("tables" to "Столы","order" to "Заказ","menu" to "Меню","reports" to "Отчёты").forEach{(k,l)->NavigationBarItem(selected=page==k,onClick={page=k},icon={PosIcon(k,if(page==k)Color(0xFF253E35)else Color(0xFFE1E7E2))},label={Text(l)},colors=NavigationBarItemDefaults.colors(selectedTextColor=Color.White,unselectedTextColor=Color(0xFFDCE5DF),indicatorColor=Color(0xFFDCE5DF)))}}}){p->Box(Modifier.fillMaxSize().padding(p)){
 when(page){
 "tables"->ExpressiveTables((1..12).map{t->val o=tableOrders[t]!!;TableUi(t,o.values.sum(),money(entries().sumOf{(o[it.optString("id")]?:0)*it.optLong("price")}))},money(sum(today()))){t->activeTable=t;basket=tableOrders[t]!!;saveTables();screen(false)}
 "order"->ExpressiveOrder(activeTable,data,money(basketSum()),::adjust,{checkout()},{tables()})
 "checkout"->ExpressiveCheckout(activeTable,data,money(basketSum()),::adjust,{basket.remove(it);saveTables();refresh()},::pay,{partialPayment()},{basket.clear();saveTables();tables()},{screen(false)})
 "menu"->ExpressiveMenu(entries().map{MenuEntry(it.optString("id"),it.optString("name"),it.optString("cat"),it.optLong("price"))},{e->val i=entries().indexOfFirst{it.optString("id")==e.id};val j=obj(e.id.ifBlank{UUID.randomUUID().toString()},e.name,e.category,e.price);if(i<0)menu.put(j)else menu.put(i,j);save();refresh()},{id->if(tableOrders.values.none{it.containsKey(id)}){val i=entries().indexOfFirst{it.optString("id")==id};if(i>=0)menu.remove(i);save();refresh()}},{tables()})
 "reports"->{val fmt=SimpleDateFormat("yyyy-MM-dd",Locale.US);val dates=(period-1 downTo 0).map{n->Calendar.getInstance().apply{add(Calendar.DAY_OF_YEAR,-n)}.let{fmt.format(it.time)}};val records=(0 until sales.length()).map{it to sales.getJSONObject(it)}.filter{it.second.optString("date") in dates};val days=dates.map{d->RevenueDay(d.takeLast(2),records.filter{it.second.optString("date")==d}.sumOf{it.second.optLong("price")})};ExpressiveReports(days,records.reversed().map{(i,j)->ReceiptUi(i.toString(),j.optString("date"),j.optInt("table"),j.optLong("price"),j.optString("name"))},records.groupingBy{it.second.optString("name")}.eachCount().toList().sortedByDescending{it.second},days.sumOf{it.amount},period,{period=it},{tables()},{backup(true)},{backup(false)})}
 }
 }}}
 }
}

@Composable private fun PosIcon(key:String,color:Color){
 Canvas(Modifier.size(25.dp)){
 val w=size.width;val h=size.height;val s=Stroke(w*.075f)
 when(key){
 "tables"->{for(x in 0..1)for(y in 0..1)drawRoundRect(color,Offset(w*(.10f+x*.45f),h*(.10f+y*.45f)),Size(w*.34f,h*.34f),androidx.compose.ui.geometry.CornerRadius(w*.06f),style=s)}
 "order"->{drawRoundRect(color,Offset(w*.19f,h*.08f),Size(w*.62f,h*.84f),androidx.compose.ui.geometry.CornerRadius(w*.08f),style=s);for(y in 0..2)drawLine(color,Offset(w*.32f,h*(.30f+y*.20f)),Offset(w*.68f,h*(.30f+y*.20f)),w*.065f)}
 "menu"->{drawCircle(color,w*.37f,style=s);drawCircle(color,w*.22f,style=s);drawLine(color,Offset(w*.92f,h*.12f),Offset(w*.92f,h*.88f),w*.065f)}
 else->{for(i in 0..2)drawRoundRect(color,Offset(w*(.12f+i*.28f),h*(.62f-i*.22f)),Size(w*.19f,h*(.28f+i*.22f)),androidx.compose.ui.geometry.CornerRadius(w*.04f))}
 }
 }
}
