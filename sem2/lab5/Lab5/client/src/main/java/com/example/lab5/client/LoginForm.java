package com.example.lab5.client;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.net.ConnectException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public class LoginForm extends JFrame {
    private final int port;
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JButton login = new JButton("Войти");
    private final JLabel status = new JLabel(" ");

    LoginForm(int port) {
        super("Lab5 · Вход");
        this.port = port;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 5));
        JLabel userLabel = new JLabel("Логин");
        userLabel.setLabelFor(username);
        JLabel passwordLabel = new JLabel("Пароль");
        passwordLabel.setLabelFor(password);
        fields.add(userLabel);
        fields.add(username);
        fields.add(passwordLabel);
        fields.add(password);
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.add(status, BorderLayout.CENTER);
        footer.add(login, BorderLayout.EAST);
        content.add(new JLabel("Сервер Lab5 · 127.0.0.1:" + port), BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(login);
        login.addActionListener(event -> signIn());
        setSize(430, 250);
        setLocationRelativeTo(null);
    }

    private void signIn() {
        String name = username.getText().strip();
        char[] secret = password.getPassword();
        try {
            if (name.isEmpty() || name.contains(":") || secret.length == 0) {
                status.setText("Введи логин и пароль.");
                return;
            }
            TaskApi api = new TaskApi(port, name, secret);
            login.setEnabled(false);
            status.setText("Подключение…");
            new SwingWorker<TaskApi.Session, Void>() {
                @Override
                protected TaskApi.Session doInBackground() throws Exception {
                    return api.login();
                }

                @Override
                protected void done() {
                    try {
                        TaskApi.Session session = get();
                        new TaskManagerForm(api, session, port).setVisible(true);
                        dispose();
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        status.setText("Вход прерван.");
                    } catch (ExecutionException exception) {
                        Throwable cause = exception.getCause();
                        status.setText(cause instanceof ConnectException
<<<<<<< HEAD
                                ? "Сервер не запущен." : cause.getMessage());
=======
                                ? "Сначала запусти сервер Lab5." : cause.getMessage());
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
                    } finally {
                        login.setEnabled(true);
                    }
                }
            }.execute();
        } finally {
            Arrays.fill(secret, '\0');
            password.setText("");
        }
    }

    public static void main(String[] args) {
        int port = args.length == 0 ? 8085 : Integer.parseInt(args[0]);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
<<<<<<< HEAD

=======
                // Use the built-in Swing look and feel.
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
            }
            new LoginForm(port).setVisible(true);
        });
    }
}
