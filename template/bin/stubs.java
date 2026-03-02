namespace javax.microedition.midlet {
    public class MIDlet { 
        public void notifyDestroyed() {} 
    }
}
namespace javax.microedition.lcdui {
    public interface CommandListener {}
    public class Display { 
        public static Display getDisplay(Object m) { return null; }
        public void setCurrent(Object d) {}
    }
    public class Form { 
        public Form(String t) {}
        public void append(String s) {}
        public void addCommand(Object c) {}
        public void setCommandListener(Object l) {}
    }
    public class Command { 
        public static int EXIT = 0;
        public Command(String l, int t, int p) {}
    }
    public interface Displayable {}
}
