package com.sardorcloud.menupos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

data class TableUi(val number:Int,val portions:Int,val amount:String)
@Composable
fun ExpressiveTables(tables:List<TableUi>, revenue:String, onTable:(Int)->Unit) {
    MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF146B50),primaryContainer=Color(0xFFBCE4CD),surface=Color(0xFFF5F8F5))) {
        Scaffold(containerColor=MaterialTheme.colorScheme.surface) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                item { Text("MENU POS",fontSize=32.sp,fontWeight=FontWeight.Bold) }
                item { Card(shape=RoundedCornerShape(32.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primary)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp)) {
                        Text("Выручка сегодня",color=Color.White,fontSize=16.sp)
                        Text(revenue,color=Color.White,fontSize=32.sp,fontWeight=FontWeight.Bold)
                    }
                } }
                item { Text("Столы · ${tables.count { it.portions==0 }} свободно",fontSize=24.sp,fontWeight=FontWeight.Bold) }
                for(zone in 0..1) {
                    item { Text(if(zone==0) "Внутри зала" else "На улице",fontSize=20.sp,fontWeight=FontWeight.Medium) }
                    val rows=tables.filter { if(zone==0) it.number<=5 else it.number>5 }.chunked(2)
                    items(rows.size) { index ->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                            for(table in rows[index]) {
                                Card(onClick={onTable(table.number)},modifier=Modifier.weight(1f),shape=RoundedCornerShape(28.dp),colors=CardDefaults.cardColors(containerColor=if(table.portions==0) MaterialTheme.colorScheme.primaryContainer else Color(0xFFFFDDB0))) {
                                    Column(Modifier.padding(20.dp)) {
                                        Text("Стол %02d".format(table.number),fontSize=24.sp,fontWeight=FontWeight.Bold)
                                        Text(if(table.portions==0) "Свободен" else "${table.portions} порц.",fontSize=16.sp)
                                        if(table.portions>0) Text(table.amount,fontSize=18.sp)
                                    }
                                }
                            }
                            if(rows[index].size==1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
