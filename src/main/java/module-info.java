module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.ikonli.javafx;
    requires static lombok;
    requires com.google.gson;
    requires okhttp3;

    opens com.example.demo to javafx.fxml;
    opens com.example.demo.controllers to javafx.fxml;
    opens com.example.demo.models to javafx.fxml, com.google.gson;

    exports com.example.demo;
    exports com.example.demo.controllers;
    exports com.example.demo.models;
    exports com.example.demo.services;
    exports com.example.demo.utils;
}