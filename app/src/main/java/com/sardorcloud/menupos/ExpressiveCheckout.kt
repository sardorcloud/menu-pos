package com.sardorcloud.menupos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun ExpressiveCheckout(table:Int,dishes:List<DishUi>,total:String,onChange:(String,Int)->Unit,onRemove:(String)->Unit,onPay:()->Unit,onSplit:()->Unit,onCancel:()->Unit,onBack:()->Unit) {
    var confirmation by remember { mutableStateOf("") }
    val selected=dishes.filter{it.quantity>0}
    Scaffold(bottomBar={
        Surface(color=Color(0xFF253E35),contentColor=Color.White) {
            Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("К оплате",fontSize=16.sp)
                Text(total,fontSize=32.sp,fontWeight=FontWeight.Bold)
                Button(onClick={confirmation="pay"},enabled=selected.isNotEmpty(),modifier=Modifier.fillMaxWidth().height(56.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFDCE5DF),contentColor=Color(0xFF253E35))){Text("Оплатить полностью",fontSize=20.sp)}
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    FilledTonalButton(onClick=onSplit,enabled=selected.isNotEmpty(),modifier=Modifier.weight(1f).height(52.dp)){Text("Разделить",fontSize=16.sp)}
                    OutlinedButton(onClick=onBack,modifier=Modifier.weight(1f).height(52.dp),colors=ButtonDefaults.outlinedButtonColors(contentColor=Color.White),shape=RoundedCornerShape(16.dp)){Text("К заказу",fontSize=16.sp)}
                }
                TextButton(onClick={confirmation="cancel"},enabled=selected.isNotEmpty(),modifier=Modifier.fillMaxWidth()){Text("Отменить заказ",color=Color(0xFFFFDAD6),fontSize=18.sp)}
            }
        }
    }){padding->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            item{Column(Modifier.padding(top=12.dp)){Text("ОПЛАТА",fontSize=12.sp,color=MaterialTheme.colorScheme.primary);Text("Счёт · Стол %02d".format(table),fontSize=28.sp,fontWeight=FontWeight.Bold);Text("Позиций: "+selected.size,color=MaterialTheme.colorScheme.onSurfaceVariant)}}
            items(selected,key={it.id}){dish->
                OutlinedCard(shape=RoundedCornerShape(18.dp),colors=CardDefaults.outlinedCardColors(containerColor=Color.White)){
                    Column(Modifier.fillMaxWidth().padding(16.dp)){
                        Text(dish.name,fontSize=22.sp,fontWeight=FontWeight.Bold)
                        Text(dish.price+" / порция",fontSize=17.sp)
                        Row(verticalAlignment=Alignment.CenterVertically){
                            FilledTonalIconButton(onClick={onChange(dish.id,-1)}){Text("−",fontSize=26.sp)}
                            AnimatedContent(dish.quantity,label="quantity"){n->Text(n.toString(),modifier=Modifier.padding(horizontal=12.dp),fontSize=22.sp)}
                            FilledIconButton(onClick={onChange(dish.id,1)}){Text("+",fontSize=26.sp)}
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick={confirmation="remove:"+dish.id}){Text("Удалить",color=MaterialTheme.colorScheme.error,fontSize=16.sp)}
                        }
                    }
                }
            }
        }
    }
    if(confirmation.isNotEmpty()){
        val action=confirmation
        AlertDialog(onDismissRequest={confirmation=""},title={Text(when(action){"pay"->"Подтвердить оплату";"cancel"->"Отменить заказ?";else->"Удалить блюдо?"})},text={Text(if(action=="pay")total else "Неоплаченные позиции будут удалены.")},confirmButton={Button(onClick={confirmation="";when(action){"pay"->onPay();"cancel"->onCancel();else->onRemove(action.removePrefix("remove:"))}}){Text("Подтвердить")}},dismissButton={TextButton(onClick={confirmation=""}){Text("Назад")}})
    }
}
