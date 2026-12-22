package com.sardorcloud.menupos
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

data class RevenueDay(val label:String,val amount:Long)
data class ReceiptUi(val id:String,val date:String,val table:Int,val amount:Long,val details:String)
@Composable
fun ExpressiveReports(days:List<RevenueDay>,receipts:List<ReceiptUi>,popular:List<Pair<String,Int>>,total:Long,period:Int,onPeriod:(Int)->Unit,onBack:()->Unit,onExport:()->Unit,onImport:()->Unit){
 Scaffold { padding ->
 LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(bottom=24.dp)){
 item{Column(Modifier.padding(top=12.dp)){Text("АНАЛИТИКА",fontSize=12.sp,color=MaterialTheme.colorScheme.primary);Text("Статистика",fontSize=30.sp,fontWeight=FontWeight.Bold)}}
 item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(1 to "Сегодня",7 to "7 дней",30 to "30 дней").forEach{(n,label)->FilterChip(selected=period==n,onClick={onPeriod(n)},label={Text(label)})}}}
 item{Card(shape=RoundedCornerShape(32.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF365C50),contentColor=Color.White)){
 Column(Modifier.fillMaxWidth().padding(24.dp)){Text("Выручка");Text("%,d сум".format(total),fontSize=32.sp,fontWeight=FontWeight.Bold);Text("Продано порций: "+receipts.size)}
 }}
 item{OutlinedCard(shape=RoundedCornerShape(18.dp),colors=CardDefaults.outlinedCardColors(containerColor=Color.White)){Column(Modifier.fillMaxWidth().padding(16.dp)){
 Text("Динамика продаж",fontSize=22.sp)
 val max=days.maxOfOrNull{it.amount}?.coerceAtLeast(1L)?:1L
 Row(Modifier.fillMaxWidth().height(160.dp),horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.Bottom){
 days.forEach{day->
 val fraction by animateFloatAsState((day.amount.toFloat()/max).coerceIn(0f,1f),label="revenue")
 Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.height(120.dp).fillMaxWidth(),contentAlignment=Alignment.BottomCenter){Box(Modifier.fillMaxWidth().height((120*fraction).dp).background(MaterialTheme.colorScheme.primary,RoundedCornerShape(8.dp)))};if(days.size<=7)Text(day.label,fontSize=12.sp)}
 }
 }
 }}}
 item{Text("Популярные блюда",fontSize=24.sp,fontWeight=FontWeight.Bold)}
 items(popular.take(5)){(name,count)->ListItem(headlineContent={Text(name)},trailingContent={Text("$count порц.")})}
 item{Text("История продаж",fontSize=24.sp,fontWeight=FontWeight.Bold)}
 if(receipts.isEmpty()) item{Text("Продаж пока нет")}
 items(receipts,key={it.id}){receipt->OutlinedCard(shape=RoundedCornerShape(18.dp),colors=CardDefaults.outlinedCardColors(containerColor=Color.White)){Column(Modifier.fillMaxWidth().padding(16.dp)){Text(receipt.date+" · Стол "+receipt.table);Text("%,d сум".format(receipt.amount),fontSize=22.sp,fontWeight=FontWeight.Bold);Text(receipt.details)}}}
 item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilledTonalButton(onClick=onExport,modifier=Modifier.weight(1f)){Text("Экспорт")};OutlinedButton(onClick=onImport,modifier=Modifier.weight(1f)){Text("Восстановить")}}}
 }
 }
}
