package com.sardorcloud.menupos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedContent
import android.graphics.BitmapFactory

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

data class DishUi(val id:String,val name:String,val category:String,val price:String,val quantity:Int)
@Composable
fun ExpressiveOrder(table:Int,dishes:List<DishUi>,total:String,onChange:(String,Int)->Unit,onCheckout:()->Unit,onBack:()->Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Все") }
    val categories=listOf("Все")+dishes.map{it.category}.distinct()
    val visible=dishes.filter{(category=="Все"||it.category==category)&&it.name.contains(query,true)}
    Scaffold(bottomBar={
        Surface(color=Color(0xFF253E35),contentColor=Color.White,tonalElevation=0.dp) {
            Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("К оплате",fontSize=16.sp)
                    Text(total,fontSize=22.sp,fontWeight=FontWeight.Bold)
                }
                Button(onClick=onCheckout,enabled=dishes.any{it.quantity>0},modifier=Modifier.height(54.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFDCE5DF),contentColor=Color(0xFF253E35))) { Text("Счёт",fontSize=20.sp) }
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                TextButton(onClick=onBack){Text("Назад",fontSize=18.sp)}
                Text("Стол %02d".format(table),fontSize=30.sp,fontWeight=FontWeight.Bold)
            }
            OutlinedTextField(value=query,onValueChange={query=it},placeholder={Text("Найти блюдо")},singleLine=true,shape=RoundedCornerShape(28.dp),modifier=Modifier.fillMaxWidth())
            LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                items(categories){c->FilterChip(selected=category==c,onClick={category=c},label={Text(c,fontSize=16.sp)})}
            }
            LazyVerticalGrid(columns=GridCells.Adaptive(155.dp),verticalArrangement=Arrangement.spacedBy(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),modifier=Modifier.weight(1f)) {
                items(visible,key={it.id}) { dish ->
                    OutlinedCard(shape=RoundedCornerShape(18.dp),colors=CardDefaults.outlinedCardColors(containerColor=Color.White)) {
                        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            DishPhoto(dish)
                            Text(dish.category,fontSize=12.sp,color=MaterialTheme.colorScheme.primary)
                            Text(dish.name,fontSize=19.sp,fontWeight=FontWeight.Bold)
                            Text(dish.price,fontSize=17.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                                FilledTonalIconButton(onClick={onChange(dish.id,-1)},enabled=dish.quantity>0){Text("−",fontSize=26.sp)}
                                AnimatedContent(targetState=dish.quantity,label="quantity"){n->Text(n.toString(),fontSize=20.sp,fontWeight=FontWeight.Bold)}
                                FilledIconButton(onClick={onChange(dish.id,1)}){Text("+",fontSize=26.sp)}
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun DishPhoto(dish:DishUi){
 val context=LocalContext.current
 val key=when{dish.name.contains("плов",true)->"plov";dish.name.contains("лагман",true)->"lagman";dish.name.contains("пепперони",true)->"pepperoni";else->null}
 val bitmap=remember(key){key?.let{runCatching{context.assets.open("food/$it.jpg").use{stream->BitmapFactory.decodeStream(stream)?.asImageBitmap()}}.getOrNull()}}
 if(bitmap!=null)Image(bitmap,dish.name,Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(12.dp)),contentScale=ContentScale.Crop)
 else Box(Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE8ECE8)),contentAlignment=Alignment.Center){Text(dish.category,fontSize=13.sp,color=Color(0xFF52665D))}
}
