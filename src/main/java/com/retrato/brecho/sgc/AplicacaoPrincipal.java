package com.retrato.brecho.sgc;

import com.retrato.brecho.sgc.ui.TelaLogin;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;

/**
 * Classe principal do SGC - Retrato Brecho.
 *
 * A aplicacao e iniciada com o contexto do Spring Boot mas sem subir o servidor
 * web, pois a interface principal e Swing (desktop).
 */
@SpringBootApplication
public class AplicacaoPrincipal {

    public static void main(String[] args) {
        // Subir o contexto do Spring sem o servidor web embutido.
        ConfigurableApplicationContext context = new SpringApplicationBuilder(AplicacaoPrincipal.class)
                .headless(false)
                .web(org.springframework.boot.WebApplicationType.NONE)
                .run(args);

        // Encerrar o contexto quando a janela principal for fechada.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (context.isActive()) {
                context.close();
            }
        }));

        // Abrir a tela de login na EDT (Event Dispatch Thread) do Swing.
        SwingUtilities.invokeLater(() -> {
            TelaLogin login = new TelaLogin(context);
            login.setVisible(true);
        });
    }
}
