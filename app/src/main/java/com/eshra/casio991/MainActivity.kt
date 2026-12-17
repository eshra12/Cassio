package com.eshra.casio991

import android.app.AlertDialog
import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.*
import android.widget.*
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=Color.rgb(18,18,18); window.navigationBarColor=Color.BLACK
        setContentView(CasioView(this))
    }
}
class CasioView(context:android.content.Context):View(context){
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private val hit=mutableListOf<Pair<RectF,String>>()
    private var expr=""; private var result="0"; private var ans=0.0
    private var shift=false; private var alpha=false; private var mode="DEG"
    private var memory=0.0; private var screenTop="Math"
    private val rows=listOf(
        listOf("SHIFT","ALPHA","▲","MODE","ON"),
        listOf("CALC","∫","x⁻¹","log□","◀","▶"),
        listOf("□/□","√","x²","x^□","log","ln"),
        listOf("(-)","°′″","hyp","sin","cos","tan"),
        listOf("RCL","ENG","("," )","S⇔D","M+"),
        listOf("7","8","9","DEL","AC"),
        listOf("4","5","6","×","÷"),
        listOf("1","2","3","+","−"),
        listOf("0",".","×10ˣ","Ans","=")
    )
    override fun onDraw(c:Canvas){
        super.onDraw(c); c.drawColor(Color.rgb(242,242,242))
        val scale=min(width/390f,height/790f); c.save(); c.translate((width-390*scale)/2,(height-790*scale)/2);c.scale(scale,scale)
        paint.style=Paint.Style.FILL
        paint.color=Color.rgb(20,20,22);c.drawRoundRect(7f,4f,383f,786f,35f,35f,paint)
        paint.color=Color.rgb(52,52,54);c.drawRoundRect(11f,8f,379f,782f,32f,32f,paint)
        paint.color=Color.rgb(22,22,23);c.drawRoundRect(16f,13f,374f,777f,30f,30f,paint)
        drawText(c,"CASIO",48f,57f,22f,Color.WHITE,true)
        drawText(c,"fx-991ES PLUS",43f,82f,13f,Color.LTGRAY,true)
        drawText(c,"NATURAL-V.P.A.M.",34f,99f,12f,Color.LTGRAY,true)
        paint.color=Color.rgb(8,8,8);c.drawRoundRect(176f,26f,338f,100f,8f,8f,paint)
        paint.color=Color.rgb(55,40,38);c.drawRoundRect(181f,31f,333f,95f,6f,6f,paint)
        drawText(c,"2nd edition",284f,115f,11f,Color.LTGRAY,false)
        paint.color=Color.BLACK;c.drawRoundRect(35f,128f,355f,263f,12f,12f,paint)
        paint.color=Color.rgb(207,229,231);c.drawRoundRect(40f,133f,350f,258f,7f,7f,paint)
        drawText(c,screenTop+"  ▲",275f,151f,11f,Color.DKGRAY,true)
        drawText(c,expr.takeLast(28),52f,207f,19f,Color.rgb(20,30,35),false)
        drawText(c,result.take(20),330f,245f,23f,Color.rgb(20,30,35),false,Paint.Align.RIGHT)
        hit.clear()
        val start=278f; val rh=50f
        rows.forEachIndexed{ri,row-> val gap=5f;val kw=(320f-gap*(row.size-1))/row.size
            row.forEachIndexed{ci,label->val x=35f+ci*(kw+gap);val y=start+ri*rh;val r=RectF(x,y,x+kw,y+39f);hit.add(r to label)
                paint.color=when(label){"AC","DEL"->Color.rgb(135,185,58);"SHIFT","ALPHA","MODE","ON"->Color.rgb(78,78,80);else->Color.rgb(103,103,106)}
                c.drawRoundRect(r,7f,7f,paint);paint.style=Paint.Style.STROKE;paint.strokeWidth=1.3f;paint.color=Color.rgb(28,28,29);c.drawRoundRect(r,7f,7f,paint);paint.style=Paint.Style.FILL
                drawText(c,label,x+kw/2,y+25f,if(label.length>4)10f else 15f,Color.WHITE,true,Paint.Align.CENTER)
            }
        }
        c.restore()
    }
    private fun drawText(c:Canvas,s:String,x:Float,y:Float,size:Float,color:Int,bold:Boolean,align:Paint.Align=Paint.Align.LEFT){
        paint.color=color;paint.textSize=size;paint.textAlign=align;paint.typeface=if(bold)Typeface.create("sans-serif",Typeface.BOLD) else Typeface.create("sans-serif",Typeface.NORMAL);c.drawText(s,x,y,paint)
    }
    override fun onTouchEvent(e:MotionEvent):Boolean{
        if(e.action!=MotionEvent.ACTION_UP)return true
        val sc=min(width/390f,height/790f);val ox=(width-390*sc)/2;val oy=(height-790*sc)/2
        val x=(e.x-ox)/sc;val y=(e.y-oy)/sc;val k=hit.firstOrNull{it.first.contains(x,y)}?.second?:return true
        val add={s:String->expr+=s}
        when(k){
            "AC"->{expr="";result="0"}
            "DEL"->{expr=expr.dropLast(1)}
            "="->{try{ans=Calc(expr,mode,ans,memory).evaluate();result=format(ans);screenTop="Math"}catch(ex:Exception){result="Math ERROR"}}
            "SHIFT"->{shift=!shift;screenTop=if(shift)"SHIFT" else "Math"}
            "ALPHA"->{alpha=!alpha;screenTop=if(alpha)"ALPHA" else "Math"}
            "MODE"->{screenTop="MODE";val opts=arrayOf("COMP","CMPLX","STAT","BASE-N","EQN","MATRIX","VECTOR","TABLE");AlertDialog.Builder(context).setTitle("MODE").setItems(opts){_,i->screenTop=opts[i];result=opts[i];invalidate()}.show()}
            "ON"->{expr="";result="0";screenTop="Math";shift=false;alpha=false}
            "sin","cos","tan","log","ln","√"->{val fn=if(shift) when(k){"sin"->"asin";"cos"->"acos";"tan"->"atan";"log"->"10^";"ln"->"e^";else->"sqrt"} else when(k){"√"->"sqrt";else->k};add("$fn(");shift=false}
            "∫"->{screenTop="CALC";AlertDialog.Builder(context).setTitle("التكامل العددي").setMessage("أدخل صيغة f(x) في سطر التعبير باستخدام x، ثم اختر CALC. الوظيفة متاحة من وضع الحساب.").setPositiveButton("حسنًا",null).show()}
            "CALC"->{try{val v=Calc(expr.replace("x","1"),mode,ans,memory).evaluate();result=format(v)}catch(ex:Exception){result="Syntax ERROR"}}
            "□/□"->{add("(")}
            "log□"->{add("log(")}
            "x²"->{add("^2")}
            "x⁻¹"->{add("^(-1)")}
            "x^□"->{add("^")}
            "×10ˣ"->{add("*10^")}
            "(-)"->{add("-")}
            "×"->{add("*")}
            "÷"->{add("/")}
            "−"->{add("-")}
            "S⇔D"->{try{result=format(Calc(expr,mode,ans,memory).evaluate())}catch(_:Exception){}}
            "M+"->{try{memory+=Calc(expr,mode,ans,memory).evaluate();result="M="+format(memory)}catch(_:Exception){result="Math ERROR"}}
            "RCL"->{add(format(memory))}
            "ENG"->{try{result=String.format("%.3e",Calc(expr,mode,ans,memory).evaluate())}catch(_:Exception){result="Math ERROR"}}
            "Ans"->{add(format(ans))}
            "hyp"->{screenTop="hyp"}
            "°′″"->{screenTop="DMS"}
            "▲"->{screenTop=if(screenTop=="Math")"History" else "Math"}
            "◀"->{expr=expr.dropLast(1)}
            "▶"->{add(" ")}
            else->{add(k.trim())}
        }
        invalidate();return true
    }
}
private fun format(v:Double):String=if(v.isNaN()||v.isInfinite())"Math ERROR" else if(abs(v)<1e-12)"0" else if(abs(v)<1e12 && v==v.toLong().toDouble())v.toLong().toString() else String.format(java.util.Locale.US,"%.10g",v)

private class Calc(private val s:String,private val mode:String,private val ans:Double,private val mem:Double){
    private var i=0
    fun evaluate():Double{val v=expr();skip();if(i<s.length)error("syntax");return v}
    private fun expr():Double{var v=term();while(true){skip();if(take('+'))v+=term() else if(take('-'))v-=term() else return v}}
    private fun term():Double{var v=power();while(true){skip();if(take('*'))v*=power() else if(take('/'))v/=power() else return v}}
    private fun power():Double{var v=unary();skip();if(take('^'))v=v.pow(power());return v}
    private fun unary():Double{skip();if(take('-'))return -unary();if(take('+'))return unary();return atom()}
    private fun atom():Double{
        skip()
        if(take('(')){val v=expr();if(!take(')'))error(")");return v}
        if(i<s.length&&(s[i].isDigit()||s[i]=='.')){val st=i;while(i<s.length&&(s[i].isDigit()||s[i]=='.'))i++;return s.substring(st,i).toDouble()}
        if(s.startsWith("π",i)){i++;return PI}
        if(s.startsWith("Ans",i)){i+=3;return ans}
        if(s.startsWith("e",i)&& (i+1==s.length||!s[i+1].isLetter())){i++;return E}
        val st=i;while(i<s.length&&s[i].isLetter())i++;val n=s.substring(st,i)
        if(n.isNotEmpty()){
            if(!take('('))error("(");val a=expr();if(!take(')'))error(")")
            val rad=if(mode=="DEG")a*PI/180 else a
            return when(n.lowercase()){
                "sin"->sin(rad);"cos"->cos(rad);"tan"->tan(rad)
                "asin"->asin(a)*(if(mode=="DEG")180/PI else 1.0)
                "acos"->acos(a)*(if(mode=="DEG")180/PI else 1.0)
                "atan"->atan(a)*(if(mode=="DEG")180/PI else 1.0)
                "log"->log10(a);"ln"->ln(a);"sqrt"->sqrt(a)
                "sinh"->sinh(a);"cosh"->cosh(a);"tanh"->tanh(a)
                "abs"->abs(a);"floor"->floor(a);"ceil"->ceil(a)
                "exp"->exp(a);"fact"->factorial(a)
                "10"->10.0.pow(a);"e"->E.pow(a)
                else->error("function")
            }
        }
        error("value")
    }
    private fun factorial(a:Double):Double{if(a<0||a>170||a%1.0!=0.0)error("factorial");var r=1.0;for(k in 2..a.toInt())r*=k;return r}
    private fun skip(){while(i<s.length&&s[i].isWhitespace())i++}
    private fun take(c:Char):Boolean{skip();if(i<s.length&&s[i]==c){i++;return true};return false}
}
