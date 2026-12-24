package by.yachtfactory.ui;

import by.yachtfactory.builder.StandardYachtBuilder;
import by.yachtfactory.io.ParallelFileService;
import by.yachtfactory.io.YachtDataParser;
import by.yachtfactory.io.YachtFileService;
import by.yachtfactory.model.Yacht;
import by.yachtfactory.service.YachtFactoryService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class YachtFactoryWindow extends JFrame {
    private final YachtFactoryService service;
    private final YachtFileService fileService;
    private final ParallelFileService parallelFileService;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Название", "Тип", "Материал", "Длина", "Ширина", "Мощность", "Скорость", "Дата", "Цена"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable yachtTable = new JTable(tableModel);
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField materialField = new JTextField();
    private final JTextField lengthField = new JTextField();
    private final JTextField widthField = new JTextField();
    private final JTextField enginePowerField = new JTextField();
    private final JTextField maxSpeedField = new JTextField();
    private final JTextField dateField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField typeField = new JTextField();
    private final DefaultListModel<String> typeListModel = new DefaultListModel<>();
    private final JList<String> typeList = new JList<>(typeListModel);
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{
            "ID", "Название", "Тип", "Длина", "Ширина", "Мощность двигателя", "Максимальная скорость", "Дата выпуска", "Цена"
    });
    private final JLabel statusLabel = new JLabel("Готово");
    private final JButton archiveButton = new JButton("Создать JAR и ZIP");
    private Integer selectedId;

    public YachtFactoryWindow(YachtFactoryService service, YachtFileService fileService) {
        super("Фабрика по изготовлению яхт");
        this.service = service;
        this.fileService = fileService;
        this.parallelFileService = new ParallelFileService(fileService);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 720));
        setSize(1450, 850);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        add(createFilePanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createStatusPanel(), BorderLayout.SOUTH);
        sortBox.addActionListener(event -> sortYachts());
        refreshTable();
        sortYachts();
    }

    private JPanel createFilePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Файлы"));

        JPanel fileButtons = new JPanel(new GridLayout(2, 6, 8, 6));
        addButton(fileButtons, "Открыть TXT...", this::reloadText);
        addButton(fileButtons, "Сохранить TXT...", this::writeText);
        addButton(fileButtons, "Сохранить JSON...", this::exportJson);
        addButton(fileButtons, "Открыть JSON...", this::importJson);
        addButton(fileButtons, "Сохранить XML...", this::exportXml);
        addButton(fileButtons, "Открыть XML (DOM)...", () -> importXml(0));
        addButton(fileButtons, "Открыть XML (SAX)...", () -> importXml(1));
        addButton(fileButtons, "Открыть XML (StAX)...", () -> importXml(2));
        addButton(fileButtons, "Проверить XSD...", this::validateXsd);
        addButton(fileButtons, "Проверить DTD...", this::validateDtd);
        addButton(fileButtons, "Параллельная запись...", this::writeParallel);
        addButton(fileButtons, "Параллельное чтение...", this::readParallel);
        panel.add(fileButtons, BorderLayout.CENTER);

        JPanel archivePanel = new JPanel(new BorderLayout());
        archivePanel.setBorder(BorderFactory.createTitledBorder("Архивация"));
        archiveButton.setToolTipText("Создать JAR и ZIP через Maven");
        archiveButton.addActionListener(event -> createArchives());
        archivePanel.add(new JLabel("Собрать приложение и ZIP-архивы в папку target"), BorderLayout.CENTER);
        archivePanel.add(archiveButton, BorderLayout.EAST);
        panel.add(archivePanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        yachtTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        yachtTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && yachtTable.getSelectedRow() >= 0) {
                int row = yachtTable.convertRowIndexToModel(yachtTable.getSelectedRow());
                int id = (int) tableModel.getValueAt(row, 0);
                selectYacht(id);
            }
        });
        panel.add(new JScrollPane(yachtTable), BorderLayout.CENTER);
        panel.add(createEditorPanel(), BorderLayout.EAST);
        return panel;
    }

    private JPanel createEditorPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Данные яхты"));
        panel.setPreferredSize(new Dimension(340, 600));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 5, 4, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        addField(panel, constraints, 0, "ID", idField);
        addField(panel, constraints, 1, "Название", nameField);
        addField(panel, constraints, 2, "Материал корпуса", materialField);
        addField(panel, constraints, 3, "Тип", typeField);
        addField(panel, constraints, 4, "Длина", lengthField);
        addField(panel, constraints, 5, "Ширина", widthField);
        addField(panel, constraints, 6, "Мощность двигателя", enginePowerField);
        addField(panel, constraints, 7, "Максимальная скорость", maxSpeedField);
        addField(panel, constraints, 8, "Дата выпуска (yyyy-MM-dd)", dateField);
        addField(panel, constraints, 9, "Цена", priceField);

        constraints.gridx = 0;
        constraints.gridy = 10;
        constraints.gridwidth = 2;
        panel.add(new JLabel("Список типов яхт"), constraints);
        constraints.gridy = 11;
        panel.add(new JScrollPane(typeList), constraints);
        typeList.setVisibleRowCount(2);
        typeList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && typeList.getSelectedValue() != null) {
                typeField.setText(typeList.getSelectedValue());
            }
        });

        JPanel buttons = new JPanel(new GridLayout(2, 2, 5, 5));
        addButton(buttons, "Добавить", this::addYacht);
        addButton(buttons, "Изменить", this::editYacht);
        addButton(buttons, "Удалить", this::deleteYacht);
        addButton(buttons, "Очистить", this::clearForm);
        constraints.gridy = 12;
        panel.add(buttons, constraints);

        JPanel sorting = new JPanel();
        sorting.add(new JLabel("Сортировка:"));
        sorting.add(sortBox);
        constraints.gridy = 13;
        panel.add(sorting, constraints);
        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        panel.add(statusLabel, BorderLayout.CENTER);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints constraints, int row, String label, JTextField field) {
        constraints.gridwidth = 1;
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        panel.add(field, constraints);
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> action.run());
        panel.add(button);
    }

    private void addYacht() {
        try {
            Yacht yacht = buildYacht(Integer.parseInt(idField.getText().trim()));
            service.add(yacht);
            refreshTable();
            clearForm();
            showMessage("Яхта добавлена");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void editYacht() {
        if (selectedId == null) {
            showMessage("Выберите яхту в таблице");
            return;
        }
        try {
            Yacht yacht = buildYacht(selectedId);
            service.update(yacht);
            refreshTable();
            showMessage("Данные яхты обновлены");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private Yacht buildYacht(int id) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("id", String.valueOf(id));
        values.put("name", nameField.getText());
        values.put("type", typeField.getText());
        values.put("hullMaterial", materialField.getText());
        values.put("length", lengthField.getText().replace(',', '.'));
        values.put("width", widthField.getText().replace(',', '.'));
        values.put("enginePower", enginePowerField.getText().replace(',', '.'));
        values.put("maxSpeed", maxSpeedField.getText().replace(',', '.'));
        values.put("productionDate", dateField.getText());
        values.put("price", priceField.getText().replace(',', '.'));
        return YachtDataParser.fromMap(values, new StandardYachtBuilder());
    }

    private void deleteYacht() {
        if (selectedId == null) {
            showMessage("Выберите яхту в таблице");
            return;
        }
        int result = JOptionPane.showConfirmDialog(
                this, "Удалить выбранную яхту?", "Подтверждение", JOptionPane.YES_NO_OPTION
        );
        if (result == JOptionPane.YES_OPTION) {
            service.delete(selectedId);
            refreshTable();
            clearForm();
            showMessage("Яхта удалена");
        }
    }

    private void selectYacht(int id) {
        Yacht yacht = service.get(id);
        if (yacht == null) {
            return;
        }
        selectedId = id;
        idField.setText(String.valueOf(yacht.getId()));
        idField.setEditable(false);
        nameField.setText(yacht.getName());
        typeField.setText(yacht.getType());
        materialField.setText(yacht.getHullMaterial());
        lengthField.setText(String.valueOf(yacht.getLength()));
        widthField.setText(String.valueOf(yacht.getWidth()));
        enginePowerField.setText(String.valueOf(yacht.getEnginePower()));
        maxSpeedField.setText(String.valueOf(yacht.getMaxSpeed()));
        dateField.setText(YachtDataParser.formatDate(yacht.getProductionDate()));
        priceField.setText(String.valueOf(yacht.getPrice()));
    }

    private void clearForm() {
        selectedId = null;
        idField.setEditable(true);
        idField.setText("");
        nameField.setText("");
        typeField.setText("");
        materialField.setText("");
        lengthField.setText("");
        widthField.setText("");
        enginePowerField.setText("");
        maxSpeedField.setText("");
        dateField.setText("");
        priceField.setText("");
        typeList.clearSelection();
        yachtTable.clearSelection();
    }

    private void sortYachts() {
        Comparator<Yacht> comparator = switch (sortBox.getSelectedIndex()) {
            case 0 -> Comparator.comparingInt(Yacht::getId);
            case 1 -> Comparator.comparing(Yacht::getName, String.CASE_INSENSITIVE_ORDER);
            case 2 -> Comparator.comparing(Yacht::getType, String.CASE_INSENSITIVE_ORDER);
            case 3 -> Comparator.comparingDouble(Yacht::getLength);
            case 4 -> Comparator.comparingDouble(Yacht::getWidth);
            case 5 -> Comparator.comparingDouble(Yacht::getEnginePower);
            case 6 -> Comparator.comparingDouble(Yacht::getMaxSpeed);
            case 7 -> Comparator.comparing(Yacht::getProductionDate);
            default -> Comparator.comparingDouble(Yacht::getPrice);
        };
        List<Yacht> yachts = service.getYachts();
        Collections.sort(yachts, comparator);
        fillTable(yachts);
    }

    private void refreshTable() {
        fillTable(service.getYachts());
        refreshTypes();
        statusLabel.setText("Количество яхт: " + service.getYachts().size());
    }

    private void refreshTypes() {
        Set<String> types = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Yacht yacht : service.getYachts()) {
            types.add(yacht.getType());
        }

        typeList.clearSelection();
        typeListModel.clear();
        for (String type : types) {
            typeListModel.addElement(type);
        }
    }

    private void fillTable(List<Yacht> yachts) {
        tableModel.setRowCount(0);
        for (Yacht yacht : yachts) {
            tableModel.addRow(new Object[]{
                    yacht.getId(), yacht.getName(), yacht.getType(), yacht.getHullMaterial(),
                    yacht.getLength(), yacht.getWidth(), yacht.getEnginePower(), yacht.getMaxSpeed(),
                    YachtDataParser.formatDate(yacht.getProductionDate()), yacht.getPrice()
            });
        }
    }

    private void reloadText() {
        Path path = chooseOpenFile("Выберите TXT-файл", "TXT-файлы (*.txt, *.enc)", "txt", "enc");
        if (path != null) {
            runBackground("Чтение TXT", () -> service.loadFromText(path));
        }
    }

    private void writeText() {
        Path path = chooseSaveFile("Сохранить TXT", "yachts.txt.enc");
        if (path != null) {
            runBackground("Запись TXT", () -> service.saveToText(path));
        }
    }

    private void exportJson() {
        Path path = chooseSaveFile("Сохранить JSON", "yachts.json.enc");
        if (path != null) {
            runBackground("Запись JSON", () -> fileService.writeJson(service.getYachts(), path));
        }
    }

    private void importJson() {
        Path path = chooseOpenFile("Выберите JSON-файл", "JSON-файлы (*.json, *.enc)", "json", "enc");
        if (path != null) {
            runBackground("Чтение JSON", () -> service.replaceAll(fileService.readJson(path)));
        }
    }

    private void exportXml() {
        Path path = chooseSaveFile("Сохранить XML", "yachts.xml.enc");
        if (path != null) {
            runBackground("Запись XML", () -> fileService.writeXml(service.getYachts(), path));
        }
    }

    private void importXml(int parser) {
        Path path = chooseOpenFile("Выберите XML-файл", "XML-файлы (*.xml, *.enc)", "xml", "enc");
        if (path != null) {
            runBackground("Чтение XML", () -> {
                if (parser == 0) {
                    service.replaceAll(fileService.readXmlDom(path));
                } else if (parser == 1) {
                    service.replaceAll(fileService.readXmlSax(path));
                } else {
                    service.replaceAll(fileService.readXmlStax(path));
                }
            });
        }
    }

    private void validateXsd() {
        Path path = chooseOpenFile("Выберите XML-файл для проверки XSD", "XML-файлы (*.xml, *.enc)", "xml", "enc");
        if (path != null) {
            runBackground("Проверка XSD", () -> fileService.validateXsd(path));
        }
    }

    private void validateDtd() {
        Path path = chooseOpenFile("Выберите XML-файл для проверки DTD", "XML-файлы (*.xml, *.enc)", "xml", "enc");
        if (path != null) {
            runBackground("Проверка DTD", () -> fileService.validateDtd(path));
        }
    }

    private void writeParallel() {
        Path jsonPath = chooseSaveFile("Сохранить JSON", "yachts.json.enc");
        if (jsonPath == null) {
            return;
        }
        Path xmlPath = chooseSaveFile("Сохранить XML", "yachts.xml.enc");
        if (xmlPath == null) {
            return;
        }
        List<Yacht> yachts = service.getYachts();
        runBackground("Параллельная запись JSON и XML",
                () -> parallelFileService.writeJsonAndXml(yachts, jsonPath, xmlPath));
    }

    private void readParallel() {
        Path jsonPath = chooseOpenFile("Выберите JSON-файл", "JSON-файлы (*.json, *.enc)", "json", "enc");
        if (jsonPath == null) {
            return;
        }
        Path xmlPath = chooseOpenFile("Выберите XML-файл", "XML-файлы (*.xml, *.enc)", "xml", "enc");
        if (xmlPath == null) {
            return;
        }

        statusLabel.setText("Параллельное чтение JSON и XML...");
        new Thread(() -> {
            try {
                ParallelFileService.ParallelReadResult result =
                        parallelFileService.readJsonAndXml(jsonPath, xmlPath);
                SwingUtilities.invokeLater(() -> {
                    Object[] options = {"Импортировать JSON", "Импортировать XML", "Отмена"};
                    int choice = JOptionPane.showOptionDialog(
                            this,
                            "JSON: " + result.jsonYachts().size() + " яхт\nXML: " + result.xmlYachts().size() + " яхт",
                            "Результат параллельного чтения",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[0]
                    );
                    if (choice == 0) {
                        service.replaceAll(result.jsonYachts());
                    } else if (choice == 1) {
                        service.replaceAll(result.xmlYachts());
                    }
                    refreshTable();
                    statusLabel.setText("Параллельное чтение завершено");
                });
            } catch (RuntimeException exception) {
                SwingUtilities.invokeLater(() -> showError(exception));
            }
        }, "parallel-read").start();
    }

    private Path chooseOpenFile(String title, String description, String... extensions) {
        JFileChooser chooser = new JFileChooser(Path.of("data").toFile());
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(description, extensions));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().toPath();
        }
        return null;
    }

    private Path chooseSaveFile(String title, String defaultName) {
        JFileChooser chooser = new JFileChooser(Path.of("data").toFile());
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter("Зашифрованные файлы (*.enc)", "enc"));
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path path = chooser.getSelectedFile().toPath();
            if (!path.getFileName().toString().toLowerCase().endsWith(".enc")) {
                path = Path.of(path.toString() + ".enc");
            }
            return path;
        }
        return null;
    }

    private void runBackground(String message, Runnable operation) {
        statusLabel.setText(message + "...");
        new Thread(() -> {
            try {
                operation.run();
                SwingUtilities.invokeLater(() -> {
                    refreshTable();
                    statusLabel.setText(message + " завершено");
                });
            } catch (RuntimeException exception) {
                SwingUtilities.invokeLater(() -> showError(exception));
            }
        }, "file-operation").start();
    }


    private void createArchives() {
        Path projectDirectory = findProjectDirectory();
        if (projectDirectory == null) {
            showMessage("Не найдена папка проекта с pom.xml и package.sh");
            return;
        }

        archiveButton.setEnabled(false);
        statusLabel.setText("Создание JAR и ZIP...");

        new Thread(() -> {
            try {
                Process process = new ProcessBuilder("bash", "package.sh")
                        .directory(projectDirectory.toFile())
                        .redirectErrorStream(true)
                        .start();

                String output = new String(
                        process.getInputStream().readAllBytes(),
                        StandardCharsets.UTF_8
                );
                int exitCode = process.waitFor();

                SwingUtilities.invokeLater(() -> {
                    archiveButton.setEnabled(true);
                    if (exitCode == 0) {
                        statusLabel.setText("Архивация завершена");
                        showMessage("JAR и ZIP созданы в папке target проекта:\n\n"
                                + "yacht-factory-1.0.0.jar\n"
                                + "yacht-factory-1.0.0-jar-with-dependencies.jar\n"
                                + "yacht-factory-1.0.0-source.zip\n"
                                + "yacht-factory-1.0.0-distribution.zip");
                    } else {
                        statusLabel.setText("Ошибка архивации");
                        JOptionPane.showMessageDialog(
                                this,
                                output.isBlank() ? "Не удалось создать архивы" : output,
                                "Ошибка архивации",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                });
            } catch (Exception exception) {
                SwingUtilities.invokeLater(() -> {
                    archiveButton.setEnabled(true);
                    showError(exception);
                });
            }
        }, "archive-project").start();
    }

    private Path findProjectDirectory() {
        Path directory = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();

        while (directory != null) {
            if (Files.isRegularFile(directory.resolve("pom.xml"))
                    && Files.isRegularFile(directory.resolve("package.sh"))) {
                return directory;
            }
            directory = directory.getParent();
        }

        return null;
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(Exception exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Ошибка: " + exception.getMessage());
    }
}