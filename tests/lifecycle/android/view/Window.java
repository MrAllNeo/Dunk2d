package android.view; public class Window {
public View decor; public int unsafeReads;
public View peekDecorView(){return decor;}
public View getDecorView(){if(decor==null)decor=new View();return decor;}
public WindowInsetsController getInsetsController(){unsafeReads++;if(decor==null)throw new NullPointerException("PhoneWindow decor absent");return decor.controller;}
}