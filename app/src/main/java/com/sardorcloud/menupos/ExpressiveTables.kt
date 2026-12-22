package com.sardorcloud.menupos
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
data class TableUi(val number:Int,val portions:Int,val amount:String)
@Composable fun ExpressiveTables(tables:List<TableUi>,revenue:String,onTable:(Int)->Unit){
 val free=tables.count{it.portions==0}
 val progress by animateFloatAsState((12-free)/12f)
 LazyColumn(Modifier.fillMaxSize().background(Color(0xFFF3F5F0)),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 item{Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("MENU / POS",fontSize=12.sp,fontWeight=FontWeight.Bold,color=Color(0xFF39735D));Text("План зала",fontSize=30.sp,fontWeight=FontWeight.Bold)};Surface(shape=RoundedCornerShape(20.dp),color=Color(0xFFDCEBDD)){Text("Открыто",Modifier.padding(12.dp),color=Color(0xFF174C35))}}}
 item{Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(listOf(Color(0xFF102F27),Color(0xFF23654D)))).padding(22.dp)){Text("ВЫРУЧКА СЕГОДНЯ",color=Color(0xFFB8D8C7),fontSize=12.sp);Text(revenue,color=Color.White,fontSize=34.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(18.dp));Row{Text("$free свободно",color=Color.White,modifier=Modifier.weight(1f));Text("${12-free} занято",color=Color(0xFFFFD39A))};Spacer(Modifier.height(8.dp));LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),color=Color(0xFFFFD39A),trackColor=Color(0xFF416C5B))}}
 for(zone in 0..1){
 val group=tables.filter{if(zone==0)it.number<=5 else it.number>5}
 item{Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(if(zone==0)"Основной зал" else "Терраса",fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));Text("${group.count{it.portions==0}} / ${group.size}",color=Color(0xFF39735D))}}
 val rows=group.chunked(3)
 items(rows.size){i->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){for(t in rows[i]){val busy=t.portions>0;val bg by animateColorAsState(if(busy)Color(0xFFFFE2BA)else Color.White);Card(onClick={onTable(t.number)},modifier=Modifier.weight(1f).height(112.dp),shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=bg)){Column(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.SpaceBetween){Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(8.dp).clip(RoundedCornerShape(8.dp)).background(if(busy)Color(0xFFBA6500)else Color(0xFF369765)));Spacer(Modifier.width(6.dp));Text(if(busy)"Занят" else "Свободен",fontSize=11.sp)};Text("%02d".format(t.number),fontSize=30.sp,fontWeight=FontWeight.Bold);Text(if(busy)t.amount else "Новый заказ",fontSize=11.sp,maxLines=1)}}};repeat(3-rows[i].size){Spacer(Modifier.weight(1f))}}}
 }
 }
}
