package com.retrato.brecho.sgc;

import com.retrato.brecho.sgc.ui.TelaLogin;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;

/**
 * Classe principal do SGC - Retrato Brecho.
 *
 * Ponto de entrada unico do sistema.
 *
 * A aplicacao continua abrindo a interface Swing, mas tambem sobe o servidor
 * web embutido do Spring Boot para expor a API REST. Isso permite testar a API
 * em http://localhost:8080/swagger-ui.html sem substituir a tela desktop.
 */
@SpringBootApplication
public class AplicacaoPrincipal {

    public static void main(String[] args) {
        // Sobe o contexto Spring com Tomcat embutido e suporte a endpoints REST.
        ConfigurableApplicationContext context = new SpringApplicationBuilder(AplicacaoPrincipal.class)
                .headless(false)
                .web(WebApplicationType.SERVLET)
                .run(args);

        // Encerrar o contexto quando a janela principal for fechada.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (context.isActive()) {
                context.close();
            }
        }));

        // Por padrao abre o Swing. Para testar somente a API, execute com:
        // --sgc.swing.enabled=false
        boolean abrirSwing = context.getEnvironment()
                .getProperty("sgc.swing.enabled", Boolean.class, true);
        if (abrirSwing) {
            SwingUtilities.invokeLater(() -> {
                TelaLogin login = new TelaLogin(context);
                login.setVisible(true);
            });
        }
    }
}
