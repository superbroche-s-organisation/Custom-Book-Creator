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
        details.add(new JLabel("<html>" + tr("hint") + "</html>"), BorderLayout.SOUTH);
        add(mode, BorderLayout.NORTH); add(details, BorderLayout.CENTER);
        setMaximumSize(new Dimension(560, 330));
        load(new BackgroundDesign(null, null, null, null, null));
        mode.addActionListener(event -> update());
        page.addColorSelectedListener(event -> update()); sidebar.addColorSelectedListener(event -> update());
        border.addColorSelectedListener(event -> update());
    }

    public BackgroundDesign design() {
        return new BackgroundDesign(new String[]{"DEFAULT", "COLORS", "GUI"}[Math.max(0, mode.getSelectedIndex())],
                hex(page), hex(sidebar), hex(border), imageName);
    }
    private static String hex(JColor color) {
        Color c = color.getColor(); return c == null ? null : String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
    public void load(BackgroundDesign value) {
        loading = true;
        try {
            mode.setSelectedIndex(switch (value.mode()) { case "COLORS" -> 1; case "GUI" -> 2; default -> 0; });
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
        colors.setVisible(mode.getSelectedIndex() != 0); imageRow.setVisible(mode.getSelectedIndex() == 2);
        revalidate(); repaint(); if (!loading) changed.run();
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
