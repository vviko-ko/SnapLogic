module com.eduvis.blocks {
    requires javafx.controls;
    requires javafx.graphics;

    exports com.eduvis.blocks.model;
    exports com.eduvis.blocks.engine;
    exports com.eduvis.blocks.ui.controller;
    exports com.eduvis.blocks.ui.view;
    exports com.eduvis.blocks.ui.dnd;

    opens com.eduvis.blocks to javafx.graphics;
    opens com.eduvis.blocks.ui.controller to javafx.graphics;
}
