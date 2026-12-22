package com.sardorcloud.menupos
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MenuEntry(val id:String,val name:String,val category:String,val price:Long)
@Composable
fun ExpressiveMenu(entries:List<MenuEntry>,onSave:(MenuEntry)->Unit,onDelete:(String)->Unit,onBack:()->Unit){
 var query by remember { mutableStateOf("") }
 var editing by remember { mutableStateOf<MenuEntry?>(null) }
 var deleting by remember { mutableStateOf<MenuEntry?>(null) }
 Scaffold(floatingActionButton={ExtendedFloatingActionButton(onClick={editing=MenuEntry("","","",0)},text={Text("Добавить блюдо")},icon={Text("+",fontSize=26.sp)})}){padding->
 Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)){
 TextButton(onClick=onBack){Text("Назад")}
 Text("Управление меню",fontSize=30.sp)
 OutlinedTextField(query,{query=it},label={Text("Поиск")},modifier=Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(24.dp))
 LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(top=12.dp,bottom=88.dp)){
 items(entries.filter{it.name.contains(query,true)},key={it.id}){entry->
 Card(shape=RoundedCornerShape(24.dp)){
 Column(Modifier.fillMaxWidth().padding(16.dp)){
 Text(entry.name,fontSize=22.sp)
 Text(entry.category+" · "+entry.price+" сум")
 Row{
 FilledTonalButton(onClick={editing=entry}){Text("Изменить")}
 TextButton(onClick={deleting=entry}){Text("Удалить",color=MaterialTheme.colorScheme.error)}
 }
 }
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
