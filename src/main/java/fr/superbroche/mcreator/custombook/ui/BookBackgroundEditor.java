package fr.superbroche.mcreator.custombook.ui;

import fr.superbroche.mcreator.custombook.element.types.CustomBook.BackgroundDesign;
import java.awt.*;
import javax.swing.*;
import net.mcreator.element.parts.TextureHolder;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.JColor;
import net.mcreator.ui.dialogs.TypedTextureSelectorDialog;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.minecraft.TextureSelectionButton;
import net.mcreator.ui.workspace.resources.TextureType;

/** Book-wide skin controls. Uses MCreator's own color and GUI texture selectors. */
public final class BookBackgroundEditor extends JPanel {
    private final JComboBox<String> mode = new JComboBox<>(new String[]{tr("default"), tr("colors"), tr("gui")});
    private final JCheckBox showMenu = new JCheckBox(tr("show_menu"), true);
    private final JColor page, sidebar, border;
    private TextureSelectionButton image;
    private String imageName = "";
    private final MCreator app;
    private final JPanel colors = new JPanel(new GridLayout(0, 2, 8, 6));
    private final JPanel imageRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final Runnable changed;
    private boolean loading;
    private Image preview;
    private final java.util.function.Supplier<TextureSelectionButton> imagePickerFactory;
    public record PreviewContent(String title, java.util.List<String> categories, int categoryIndex,
                                 int pageIndex, int pageCount, boolean writing, boolean signing) {}
    private java.util.function.Supplier<PreviewContent> previewContent = () ->
            new PreviewContent("Custom Book", java.util.List.of("General"), 0, 0, 1, false, false);
    private java.util.function.Consumer<Graphics2D> pageRenderer = graphics -> {
        graphics.setColor(new Color(0x38291E)); graphics.setFont(new Font("SansSerif", Font.BOLD, 18));
        centered(graphics, "Page 1", 128, 24, 228);
        graphics.setColor(new Color(0xDDCDAA)); graphics.fillRect(14, 33, 228, 1);
    };
    private final JPanel fullPreview = new JPanel() {
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D)graphics.create();
            Dimension design = previewDesignSize();
            double scale = Math.max(.05, Math.min((getWidth() - 36.0) / (design.width + 6), (getHeight() - 36.0) / (design.height + 6)));
            g.translate((getWidth() - design.width * scale) / 2, (getHeight() - design.height * scale) / 2);
            g.scale(scale, scale); paintFullBook(g); g.dispose();
        }
    };

    private static String tr(String key) { return L10N.t("custombook.background." + key); }

    public BookBackgroundEditor(MCreator app, Runnable changed) {
        this(app, changed, () -> new TextureSelectionButton(new TypedTextureSelectorDialog(app, TextureType.SCREEN), 64));
    }
    private BookBackgroundEditor(MCreator app, Runnable changed, java.util.function.Supplier<TextureSelectionButton> imagePickerFactory) {
        super(new BorderLayout(6, 8)); this.app = app; this.changed = changed;
        this.imagePickerFactory = imagePickerFactory;
        setBorder(BorderFactory.createTitledBorder(tr("title")));
        page = new JColor(app, false, false); sidebar = new JColor(app, false, false); border = new JColor(app, false, false);
        colors.add(new JLabel(tr("page"))); colors.add(page);
        colors.add(new JLabel(tr("sidebar"))); colors.add(sidebar);
        colors.add(new JLabel(tr("border"))); colors.add(border);
        image = newImagePicker();
        imageRow.add(new JLabel(tr("image"))); imageRow.add(image);
        JPanel details = new JPanel(new BorderLayout(6, 6));
        details.add(colors, BorderLayout.NORTH); details.add(imageRow, BorderLayout.CENTER);
        details.add(new JLabel("<html><div style='width: 250px'>" + tr("hint") + "</div></html>"), BorderLayout.SOUTH);
        JPanel options = new JPanel(new GridLayout(0, 1, 0, 8)); options.add(mode); options.add(showMenu);
        add(options, BorderLayout.NORTH); add(details, BorderLayout.CENTER);
        fullPreview.setBorder(BorderFactory.createTitledBorder(tr("preview")));
        fullPreview.setPreferredSize(new Dimension(620, 520)); fullPreview.setMinimumSize(new Dimension(280, 280));
        setMaximumSize(new Dimension(560, 330));
        load(new BackgroundDesign(null, null, null, null, null));
        mode.addActionListener(event -> update());
        showMenu.addActionListener(event -> update());
        page.addColorSelectedListener(event -> update()); sidebar.addColorSelectedListener(event -> update());
        border.addColorSelectedListener(event -> update());
    }

    public BackgroundDesign design() {
        return new BackgroundDesign(new String[]{"DEFAULT", "COLORS", "GUI"}[Math.max(0, mode.getSelectedIndex())],
                hex(page), hex(sidebar), hex(border), imageName, showMenu.isSelected());
    }
    private static String hex(JColor color) {
        Color c = color.getColor(); return c == null ? null : String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
    public void load(BackgroundDesign value) {
        loading = true;
        try {
            mode.setSelectedIndex(switch (value.mode()) { case "COLORS" -> 1; case "GUI" -> 2; default -> 0; });
            showMenu.setSelected(value.showMenu());
            page.setColor(Color.decode(value.page())); sidebar.setColor(Color.decode(value.sidebar())); border.setColor(Color.decode(value.border()));
            // Native setTexture(null) does not clear a prior selection. A fresh
            // picker also preserves missing references without silently replacing them.
            if (!imageName.equals(value.image())) {
                imageRow.remove(image); image = newImagePicker(); imageRow.add(image);
            }
            imageName = value.image();
            if (!imageName.isEmpty()) image.setTexture(new TextureHolder(app == null ? null : app.getWorkspace(), imageName));
            refreshPreview();
        } finally { loading = false; }
        update();
    }
    private void refreshPreview() {
        preview = null;
        try { if (!imageName.isEmpty()) { var icon = new TextureHolder(app == null ? null : app.getWorkspace(), imageName).getImageIcon(TextureType.SCREEN); if (icon != null) preview = icon.getImage(); } }
        catch (RuntimeException missingResource) { /* Retain the saved reference; paint the color fallback. */ }
    }
    private TextureSelectionButton newImagePicker() {
        TextureSelectionButton picker = imagePickerFactory.get();
        picker.addTextureSelectedListener(event -> {
            imageName = picker.hasTexture() ? picker.getTextureHolder().getRawTextureName() : "";
            refreshPreview(); update();
        });
        return picker;
    }
    private void update() {
        colors.setVisible(mode.getSelectedIndex() == 1); imageRow.setVisible(mode.getSelectedIndex() == 2);
        revalidate(); repaint(); refreshBookPreview(); if (!loading) changed.run();
    }
    public JComponent bookPreview() { return fullPreview; }
    public void setPreviewContent(java.util.function.Supplier<PreviewContent> content, java.util.function.Consumer<Graphics2D> renderer) {
        previewContent = content; pageRenderer = renderer; refreshBookPreview();
    }
    public void refreshBookPreview() { fullPreview.repaint(); }
    public Dimension previewDesignSize() {
        PreviewContent content = previewContent.get();
        return new Dimension(showMenu.isSelected() ? 410 : 256,
                320 + (content.writing() ? (showMenu.isSelected() ? 50 : 64) : 0));
    }
    public void paintFullBook(Graphics2D graphics) {
        BackgroundDesign d = design(); PreviewContent content = previewContent.get();
        int pageX = d.showMenu() ? 154 : 0;
        boolean defaults = "DEFAULT".equals(d.mode());
        if (d.showMenu()) {
            graphics.setColor(new Color(defaults ? 0xEE28231F : Color.decode(d.border()).getRGB(), true)); graphics.fillRect(0, 0, 140, 320);
            graphics.setColor(Color.decode(defaults ? "#342D27" : d.sidebar())); graphics.fillRect(5, 5, 130, 310);
        }
        graphics.setColor(Color.decode(defaults ? "#6C5033" : d.border())); graphics.fillRect(pageX - 3, -3, 262, 326);
        graphics.setColor(Color.decode(defaults ? "#FFF4D6" : d.page())); graphics.fillRect(pageX, 0, 256, 320);
        if ("GUI".equals(d.mode()) && preview != null) {
            Graphics2D g = (Graphics2D)graphics.create(); g.clipRect(0, 0, d.showMenu() ? 410 : 256, 320);
            g.drawImage(preview, d.showMenu() ? 0 : -154, 0, 410, 320, null); g.dispose();
        }
        if (d.showMenu()) {
            Graphics2D g = (Graphics2D)graphics.create(); g.clipRect(7, 7, 126, 305);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12)); g.setColor(new Color(0xFFE5B8));
            centered(g, content.title(), 70, 25, 122);
            int first = Math.max(0, Math.min(content.categoryIndex(), Math.max(0, content.categories().size() - 11)));
            for (int i = first; i < Math.min(first + 11, content.categories().size()); i++) {
                int y = 42 + (i - first) * 23;
                if (i == content.categoryIndex()) { g.setColor(new Color(0x5C4A3A)); g.fillRect(10, y - 4, 116, 19); }
                g.setColor(new Color(0xFFE8B8)); g.drawString(fit(g, content.categories().get(i), 114), 13, y + 10);
            }
            if (content.writing()) { g.setColor(new Color(0xFFE5B8)); centered(g, content.signing() ? "Sign book..." : "Read only", 70, 311, 122); }
            g.dispose();
        } else if (content.writing()) {
            graphics.setFont(new Font("SansSerif", Font.PLAIN, 12)); graphics.setColor(new Color(0xFFE5B8));
            centered(graphics, content.signing() ? "Sign book..." : "Read only", 128, 347, 240);
        }
        Graphics2D pageGraphics = (Graphics2D)graphics.create(); pageGraphics.translate(pageX, 0); pageGraphics.clipRect(0, 0, 256, 320);
        pageRenderer.accept(pageGraphics);
        pageGraphics.setColor(new Color(0x806B52)); pageGraphics.setFont(new Font("SansSerif", Font.PLAIN, 10));
        centered(pageGraphics, (content.pageIndex() + 1) + " / " + Math.max(1, content.pageCount()), 128, 314, 230);
        pageGraphics.dispose();
    }
    private static String fit(Graphics2D graphics, String value, int width) {
        String text = value == null ? "" : value;
        while (!text.isEmpty() && graphics.getFontMetrics().stringWidth(text) > width)
            text = text.substring(0, text.offsetByCodePoints(text.length(), -1));
        return text;
    }
    private static void centered(Graphics2D graphics, String value, int x, int baseline, int width) {
        String text = fit(graphics, value, width); graphics.drawString(text, x - graphics.getFontMetrics().stringWidth(text) / 2, baseline);
    }
    public void paintPage(Graphics2D graphics) {
        BackgroundDesign d = design();
        graphics.setColor(Color.decode("DEFAULT".equals(d.mode()) ? "#6C5033" : d.border())); graphics.fillRect(-3, -3, 262, 326);
        graphics.setColor(Color.decode("DEFAULT".equals(d.mode()) ? "#FFF4D6" : d.page())); graphics.fillRect(0, 0, 256, 320);
        if ("GUI".equals(d.mode()) && preview != null) {
            Graphics2D g = (Graphics2D) graphics.create(); g.clipRect(0, 0, 256, 320);
            // Same complete-book skin coordinates as the in-game screen (140 + 14 + 256).
            g.drawImage(preview, -154, 0, 410, 320, null); g.dispose();
        }
    }
}
