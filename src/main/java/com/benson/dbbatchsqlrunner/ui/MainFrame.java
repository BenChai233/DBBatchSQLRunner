package com.benson.dbbatchsqlrunner.ui;

import com.benson.dbbatchsqlrunner.config.ConfigStore;
import com.benson.dbbatchsqlrunner.config.DbConfig;
import com.benson.dbbatchsqlrunner.config.DefaultConfigs;
import com.benson.dbbatchsqlrunner.config.EnvironmentConfigStore;
import com.benson.dbbatchsqlrunner.service.DbService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDropEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class MainFrame extends JFrame {
    private static final String KEY_LAST_ENV = "last.env";
    private static final String KEY_LAST_PREFIX = "last.prefix";
    private static final String KEY_LAST_SQL = "last.sqlPath";

    private final ConfigStore configStore = new ConfigStore();
    private final EnvironmentConfigStore environmentConfigStore = new EnvironmentConfigStore();
    private final Properties props = configStore.load();
    private final DbService dbService = new DbService();
    private final List<DbConfig> environments = new ArrayList<>();

    private final JComboBox<String> envCombo = new JComboBox<>();
    private final JTextField dbUrlField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField prefixField = new JTextField();
    private final JTextField sqlPathField = new JTextField();
    private final JTextArea logArea = new JTextArea();
    private final JProgressBar progressBar = new JProgressBar();
    private String activeEnvName;
    private boolean applyingEnvironment;

    public MainFrame() {
        setTitle("DB Batch SQL Runner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));

        JPanel formPanel = buildFormPanel();
        JScrollPane logPane = new JScrollPane(logArea);
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        add(formPanel, BorderLayout.NORTH);
        add(logPane, BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);

        loadInitialValues();
        bindEvents();
        installFileDrop();

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel("Env"), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(envCombo, c);
        c.gridx = 2;
        c.weightx = 0;
        JPanel envButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JButton addEnvBtn = new JButton("Add Env");
        JButton saveEnvBtn = new JButton("Save Env");
        JButton deleteEnvBtn = new JButton("Delete Env");
        envButtonPanel.add(addEnvBtn);
        envButtonPanel.add(saveEnvBtn);
        envButtonPanel.add(deleteEnvBtn);
        panel.add(envButtonPanel, c);

        row++;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel("DB URL"), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(dbUrlField, c);

        row++;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel("Username"), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(usernameField, c);

        row++;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel("Password"), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(passwordField, c);

        row++;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel("DB Prefix"), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(prefixField, c);

        row++;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel("SQL File"), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(sqlPathField, c);
        c.gridx = 2;
        c.weightx = 0;
        JButton chooseBtn = new JButton("Choose");
        panel.add(chooseBtn, c);

        row++;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        JButton testBtn = new JButton("Test Connection");
        panel.add(testBtn, c);
        c.gridx = 1;
        c.weightx = 1;
        JButton execBtn = new JButton("Execute");
        panel.add(execBtn, c);

        chooseBtn.addActionListener(e -> chooseSqlFile());
        testBtn.addActionListener(e -> testConnection());
        execBtn.addActionListener(e -> executeSql());
        addEnvBtn.addActionListener(e -> addEnvironment());
        saveEnvBtn.addActionListener(e -> saveEnvironment());
        deleteEnvBtn.addActionListener(e -> deleteEnvironment());

        return panel;
    }

    private void bindEvents() {
        envCombo.addActionListener(e -> {
            if (applyingEnvironment) {
                return;
            }
            saveCurrentEnvironment();
            applyEnvSelection();
        });
    }

    private void loadInitialValues() {
        environments.clear();
        environments.addAll(environmentConfigStore.load(props));
        String lastEnv = props.getProperty(KEY_LAST_ENV, DefaultConfigs.ENV_UAT);
        prefixField.setText(props.getProperty(KEY_LAST_PREFIX, ""));
        sqlPathField.setText(props.getProperty(KEY_LAST_SQL, ""));
        refreshEnvCombo(lastEnv);
        applyEnvSelection();
    }

    private void applyEnvSelection() {
        String env = (String) envCombo.getSelectedItem();
        DbConfig config = findEnvironment(env);
        if (config == null) {
            return;
        }
        dbUrlField.setEditable(true);
        usernameField.setEditable(true);
        passwordField.setEditable(true);
        dbUrlField.setText(config.getDbUrl());
        usernameField.setText(config.getUsername());
        passwordField.setText(config.getPassword());
        activeEnvName = env;
    }

    private void installFileDrop() {
        new DropTarget(sqlPathField, new DropTargetAdapter() {
            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    List<File> files = (List<File>) dtde.getTransferable()
                            .getTransferData(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
                    if (!files.isEmpty()) {
                        sqlPathField.setText(files.get(0).getAbsolutePath());
                        saveProps();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainFrame.this, "Drop failed: " + ex.getMessage());
                }
            }
        });
    }

    private void chooseSqlFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            sqlPathField.setText(chooser.getSelectedFile().getAbsolutePath());
            saveProps();
        }
    }

    private DbConfig getActiveConfig() {
        String env = (String) envCombo.getSelectedItem();
        return new DbConfig(env,
                dbUrlField.getText().trim(),
                usernameField.getText().trim(),
                new String(passwordField.getPassword()));
    }

    private void addEnvironment() {
        saveCurrentEnvironment();
        String envName = JOptionPane.showInputDialog(this, "Environment name:");
        envName = envName == null ? "" : envName.trim();
        if (envName.isEmpty()) {
            return;
        }
        if (findEnvironment(envName) != null) {
            JOptionPane.showMessageDialog(this, "Environment already exists.");
            return;
        }
        environments.add(new DbConfig(envName, "", "", ""));
        refreshEnvCombo(envName);
        applyEnvSelection();
        saveProps();
    }

    private void saveEnvironment() {
        if (saveCurrentEnvironment()) {
            saveProps();
            JOptionPane.showMessageDialog(this, "Environment saved.");
        }
    }

    private void deleteEnvironment() {
        String env = (String) envCombo.getSelectedItem();
        if (env == null || environments.size() <= 1) {
            JOptionPane.showMessageDialog(this, "At least one environment is required.");
            return;
        }
        int result = JOptionPane.showConfirmDialog(this,
                "Delete environment [" + env + "]?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        for (int i = 0; i < environments.size(); i++) {
            if (env.equals(environments.get(i).getEnvName())) {
                environments.remove(i);
                break;
            }
        }
        activeEnvName = null;
        refreshEnvCombo(environments.get(0).getEnvName());
        applyEnvSelection();
        saveProps();
    }

    private boolean saveCurrentEnvironment() {
        if (activeEnvName == null) {
            return true;
        }
        String env = activeEnvName;
        DbConfig config = new DbConfig(env,
                dbUrlField.getText().trim(),
                usernameField.getText().trim(),
                new String(passwordField.getPassword()));
        for (int i = 0; i < environments.size(); i++) {
            if (env.equals(environments.get(i).getEnvName())) {
                environments.set(i, config);
                return true;
            }
        }
        return false;
    }

    private DbConfig findEnvironment(String envName) {
        if (envName == null) {
            return null;
        }
        for (DbConfig config : environments) {
            if (envName.equals(config.getEnvName())) {
                return config;
            }
        }
        return null;
    }

    private void refreshEnvCombo(String selectedEnv) {
        applyingEnvironment = true;
        envCombo.removeAllItems();
        for (DbConfig config : environments) {
            envCombo.addItem(config.getEnvName());
        }
        if (findEnvironment(selectedEnv) != null) {
            envCombo.setSelectedItem(selectedEnv);
        } else if (!environments.isEmpty()) {
            envCombo.setSelectedItem(environments.get(0).getEnvName());
        }
        applyingEnvironment = false;
    }

    private void testConnection() {
        DbConfig config = getActiveConfig();
        if (config.getDbUrl().isEmpty()) {
            JOptionPane.showMessageDialog(this, "DB URL is required.");
            return;
        }
        saveProps();
        logArea.append("Testing connection...\n");
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() {
                try {
                    List<String> dbs = dbService.listDatabases(config);
                    publish("OK: " + dbs.size() + " databases found.");
                } catch (Exception ex) {
                    publish("FAILED: " + ex.getMessage());
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) {
                    logArea.append(msg + "\n");
                }
            }
        };
        worker.execute();
    }

    private void executeSql() {
        DbConfig config = getActiveConfig();
        String prefix = prefixField.getText().trim();
        String sqlPath = sqlPathField.getText().trim();

        if (config.getDbUrl().isEmpty() || config.getUsername().isEmpty()) {
            JOptionPane.showMessageDialog(this, "DB URL/Username is required.");
            return;
        }
        if (prefix.isEmpty()) {
            JOptionPane.showMessageDialog(this, "DB Prefix is required.");
            return;
        }
        if (sqlPath.isEmpty() || !Files.exists(Paths.get(sqlPath))) {
            JOptionPane.showMessageDialog(this, "SQL file not found.");
            return;
        }

        saveProps();
        progressBar.setIndeterminate(true);
        logArea.append("Executing SQL for prefix: " + prefix + "\n");

        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() {
                try {
                    List<String> databases = dbService.listDatabases(config);
                    List<String> targets = dbService.filterByPrefix(databases, prefix);
                    publish("Targets: " + targets.size());
                    if (targets.isEmpty()) {
                        return null;
                    }
                    dbService.executeForDatabases(config, targets, Paths.get(sqlPath), this::publish);
                } catch (Exception ex) {
                    publish("FAILED: " + ex.getMessage());
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) {
                    logArea.append(msg + "\n");
                }
            }

            @Override
            protected void done() {
                progressBar.setIndeterminate(false);
                logArea.append("Done.\n");
            }
        };
        worker.execute();
    }

    private void saveProps() {
        saveCurrentEnvironment();
        props.setProperty(KEY_LAST_ENV, String.valueOf(envCombo.getSelectedItem()));
        props.setProperty(KEY_LAST_PREFIX, prefixField.getText().trim());
        props.setProperty(KEY_LAST_SQL, sqlPathField.getText().trim());
        environmentConfigStore.save(props, environments);
        configStore.save(props);
    }
}
