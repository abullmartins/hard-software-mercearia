/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.control;

import br.com.hardsoftware.mercearia.view.TelaLogin;
import com.formdev.flatlaf.FlatLightLaf;

/**
 *
 * @author erbert
 */
public class MercadoStart {

    public static void main(String args[]) {
        org.slf4j.bridge.SLF4JBridgeHandler.removeHandlersForRootLogger();
        org.slf4j.bridge.SLF4JBridgeHandler.install();
        FlatLightLaf.setup();
        TelaLogin.main();
    }
}
