import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ToDoGUI extends JFrame {
    private List<Task> tasks;
    private int nextId = 1;
    
    // Componentes de la interfaz
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField txtTitle, txtDesc, txtDate, txtCategory;
    private JComboBox<Task.Priority> cmbPriority;

    public ToDoGUI() {
        tasks = new ArrayList<>();
        
        // Configuración de la ventana principal
        setTitle("Gestor de Tareas (To-Do List)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setLayout(new BorderLayout(10, 10));

        // --- PANEL SUPERIOR: Formulario de entrada ---
        JPanel inputPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Nueva Tarea"));
        
        JPanel fieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // Campos
        fieldsPanel.add(new JLabel("Título:"));
        txtTitle = new JTextField(12);
        fieldsPanel.add(txtTitle);

        fieldsPanel.add(new JLabel("Desc:"));
        txtDesc = new JTextField(12);
        fieldsPanel.add(txtDesc);

        fieldsPanel.add(new JLabel("Fecha (YYYY-MM-DD):"));
        txtDate = new JTextField(8);
        fieldsPanel.add(txtDate);

        fieldsPanel.add(new JLabel("Prioridad:"));
        cmbPriority = new JComboBox<>(Task.Priority.values());
        fieldsPanel.add(cmbPriority);

        fieldsPanel.add(new JLabel("Categoría:"));
        txtCategory = new JTextField(8);
        fieldsPanel.add(txtCategory);

        // Botón Agregar
        JButton btnAdd = new JButton("Agregar Tarea");
        btnAdd.setBackground(new Color(70, 130, 180)); // Azul acero
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> addTask());
        fieldsPanel.add(btnAdd);

        inputPanel.add(fieldsPanel);
        
        // --- PANEL CENTRAL: Tabla ---
        String[] columnNames = {"ID", "Estado", "Título", "Descripción", "Vencimiento", "Prioridad", "Categoría"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override // Hacer que las celdas no sean editables directamente
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(25);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Solo seleccionar una fila a la vez
        JScrollPane scrollPane = new JScrollPane(taskTable);

        // --- PANEL INFERIOR: Botones de acción ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnComplete = new JButton("Marcar Completada/Pendiente");
        JButton btnDelete = new JButton("Eliminar Tarea");
        btnDelete.setBackground(new Color(220, 53, 69)); // Rojo
        btnDelete.setForeground(Color.WHITE);

        btnComplete.addActionListener(e -> toggleTaskStatus());
        btnDelete.addActionListener(e -> deleteTask());

        actionPanel.add(btnComplete);
        actionPanel.add(btnDelete);

        // Agregar todo a la ventana
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void addTask() {
        String title = txtTitle.getText().trim();
        String desc = txtDesc.getText().trim();
        String dateStr = txtDate.getText().trim();
        String category = txtCategory.getText().trim();
        Task.Priority priority = (Task.Priority) cmbPriority.getSelectedItem();

        // Validaciones básicas
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El título es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate dueDate = null;
        if (!dateStr.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use AAAA-MM-DD", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        Task newTask = new Task(nextId++, title, desc, dueDate, priority, category);
        tasks.add(newTask);
        refreshTable();
        clearInputs();
    }

    private void toggleTaskStatus() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una tarea primero.");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        for (Task t : tasks) {
            if (t.getId() == taskId) {
                t.setCompleted(!t.isCompleted());
                break;
            }
        }
        refreshTable();
    }

    private void deleteTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una tarea para eliminar.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Seguro que desea eliminar esta tarea?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int taskId = (int) tableModel.getValueAt(selectedRow, 0);
            tasks.removeIf(t -> t.getId() == taskId);
            refreshTable();
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0); // Limpiar tabla
        for (Task t : tasks) {
            Object[] rowData = {
                t.getId(),
                t.getStatusString(),
                t.getTitle(),
                t.getDescription(),
                t.getFormattedDate(),
                t.getPriority(),
                t.getCategory()
            };
            tableModel.addRow(rowData);
        }
    }

    private void clearInputs() {
        txtTitle.setText("");
        txtDesc.setText("");
        txtDate.setText("");
        txtCategory.setText("");
        cmbPriority.setSelectedIndex(1); // Reset a MEDIUM
        txtTitle.requestFocus();
    }
}