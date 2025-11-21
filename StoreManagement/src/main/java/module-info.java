module StoreManagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.core;
    requires java.desktop;
    
    exports gui;
    exports parts;
    exports save_load;
    exports exceptions;
    
    opens gui to javafx.fxml;
}
