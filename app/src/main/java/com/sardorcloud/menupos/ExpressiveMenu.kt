package com.sardorcloud.menupos
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MenuEntry(val id:String,val name:String,val category:String,val price:Long)
@Composable
fun ExpressiveMenu(entries:List<MenuEntry>,onSave:(MenuEntry)->Unit,onDelete:(String)->Unit,onBack:()->Unit){
 var query by remember { mutableStateOf("") }
 var editing by remember { mutableStateOf<MenuEntry?>(null) }
 var deleting by remember { mutableStateOf<MenuEntry?>(null) }
 Column(Modifier.fillMaxSize().padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(Modifier.fillMaxWidth().padding(top=12.dp),verticalAlignment=Alignment.CenterVertically){
 Column(Modifier.weight(1f)){Text("КАТАЛОГ",fontSize=12.sp,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold);Text("Меню",fontSize=30.sp,fontWeight=FontWeight.Bold);Text("${entries.size} позиций",color=MaterialTheme.colorScheme.onSurfaceVariant)}
 Button(onClick={editing=MenuEntry("","","",0)},shape=RoundedCornerShape(16.dp),modifier=Modifier.height(52.dp)){Text("+  Добавить")}
 }
 OutlinedTextField(query,{query=it},placeholder={Text("Найти блюдо")},modifier=Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(16.dp))
 LazyColumn(modifier=Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=16.dp)){
 items(entries.filter{it.name.contains(query,true)},key={it.id}){entry->
 OutlinedCard(shape=RoundedCornerShape(18.dp),colors=CardDefaults.outlinedCardColors(containerColor=Color.White)){
 Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically){
 Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
 Text(entry.category,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
 Text(entry.name,fontSize=17.sp,fontWeight=FontWeight.SemiBold)
 Text(if(entry.price>0) "%,d".format(entry.price).replace(',',' ')+" сум" else "Укажите цену",fontSize=16.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
 }
 FilledTonalIconButton(onClick={editing=entry},modifier=Modifier.size(44.dp)){MenuActionIcon(false)}
 Spacer(Modifier.width(4.dp))
 OutlinedIconButton(onClick={deleting=entry},modifier=Modifier.size(44.dp)){MenuActionIcon(true)}
 }
 }
 }
 }
 }
 editing?.let{entry->
 key(entry.id){
 var name by remember{mutableStateOf(entry.name)}
 var category by remember{mutableStateOf(entry.category)}
 var price by remember{mutableStateOf(entry.price.toString())}
 val valid=name.isNotBlank()&&category.isNotBlank()&&(price.toLongOrNull()?:-1)>0
 AlertDialog(onDismissRequest={editing=null},title={Text("Блюдо")},text={
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
 OutlinedTextField(name,{name=it},label={Text("Название")},singleLine=true)
 OutlinedTextField(category,{category=it},label={Text("Категория")},singleLine=true)
 OutlinedTextField(price,{price=it},label={Text("Цена, сум")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
 }
 },confirmButton={Button(enabled=valid,onClick={onSave(entry.copy(name=name.trim(),category=category.trim(),price=price.toLong()));editing=null}){Text("Сохранить")}},dismissButton={TextButton(onClick={editing=null}){Text("Отмена")}})
 }
 }
 deleting?.let{entry->AlertDialog(onDismissRequest={deleting=null},title={Text("Удалить блюдо?")},text={Text(entry.name)},confirmButton={Button(onClick={onDelete(entry.id);deleting=null}){Text("Удалить")}},dismissButton={TextButton(onClick={deleting=null}){Text("Отмена")}})}
}

@Composable private fun MenuActionIcon(delete:Boolean){
 val color=if(delete)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
 Canvas(Modifier.size(22.dp)){
 val w=size.width;val h=size.height;val stroke=w*.08f
 if(delete){drawLine(color,Offset(w*.15f,h*.23f),Offset(w*.85f,h*.23f),stroke);drawLine(color,Offset(w*.37f,h*.10f),Offset(w*.63f,h*.10f),stroke);drawRoundRect(color,Offset(w*.25f,h*.30f),Size(w*.50f,h*.60f),androidx.compose.ui.geometry.CornerRadius(w*.06f),style=Stroke(stroke));for(x in listOf(.42f,.58f))drawLine(color,Offset(w*x,h*.42f),Offset(w*x,h*.76f),stroke)}
 else{drawLine(color,Offset(w*.22f,h*.78f),Offset(w*.78f,h*.22f),w*.18f);drawLine(color,Offset(w*.12f,h*.88f),Offset(w*.35f,h*.82f),stroke);drawLine(color,Offset(w*.12f,h*.88f),Offset(w*.18f,h*.65f),stroke)}
 }
}
