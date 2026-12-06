import fr.superbroche.mcreator.custombook.element.types.CustomBook.BackgroundDesign;
import fr.superbroche.mcreator.custombook.ui.BookBackgroundEditor;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.swing.*;
import net.mcreator.ui.*;
import net.mcreator.ui.component.JColor;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.workspace.Workspace;

/** Native color events, texture selection/reload and pixels of the page preview. */
public final class NativeBookBackgroundUITest {
    public static void verify(Workspace workspace) throws Exception {
        if (net.mcreator.ui.laf.themes.Theme.current() == null) {
            net.mcreator.ui.laf.themes.ThemeManager.loadThemes();
            net.mcreator.ui.laf.themes.ThemeManager.applySelectedTheme();
        }
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); unsafeField.setAccessible(true);
        TestMCreator app = (TestMCreator) ((sun.misc.Unsafe)unsafeField.get(null)).allocateInstance(TestMCreator.class);
        Field field = MCreatorFrame.class.getDeclaredField("workspace"); field.setAccessible(true); field.set(app, workspace);
        var folder = workspace.getFolderManager().getTexturesFolder(TextureType.SCREEN).toPath(); Files.createDirectories(folder);
        BufferedImage skin = new BufferedImage(410,320,BufferedImage.TYPE_INT_ARGB);
        var drawing = skin.createGraphics(); drawing.setColor(Color.BLUE); drawing.fillRect(0,0,410,320);
        drawing.setColor(Color.GREEN); drawing.fillRect(154,0,256,320); drawing.dispose();
        ImageIO.write(skin,"png",folder.resolve("background_audit.png").toFile());
        AtomicInteger edits = new AtomicInteger(); BookBackgroundEditor[] editor = new BookBackgroundEditor[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                var constructor = BookBackgroundEditor.class.getDeclaredConstructor(MCreator.class, Runnable.class, java.util.function.Supplier.class);
                constructor.setAccessible(true);
                java.util.function.Supplier<net.mcreator.ui.minecraft.TextureSelectionButton> picker = () -> {
                    try {
                        // Keep the genuine native texture widget while avoiding
                        // construction of an AWT window in this headless fixture.
                        var allocator = (sun.misc.Unsafe)unsafeField.get(null);
                        var dialog = (net.mcreator.ui.dialogs.TypedTextureSelectorDialog)allocator.allocateInstance(net.mcreator.ui.dialogs.TypedTextureSelectorDialog.class);
                        for (Class<?> type = dialog.getClass(); type.getName().startsWith("net.mcreator"); type = type.getSuperclass())
                            for (Field f : type.getDeclaredFields()) {
                                Object value = f.getType() == MCreator.class ? app : f.getType() == TextureType.class ? TextureType.SCREEN :
                                        f.getType() == JButton.class ? new JButton() : null;
                                if (value != null) { f.setAccessible(true); f.set(dialog, value); }
                            }
                        return new net.mcreator.ui.minecraft.TextureSelectionButton(dialog, 64);
                    } catch (ReflectiveOperationException failure) { throw new AssertionError(failure); }
                };
                editor[0] = constructor.newInstance(app, (Runnable)edits::incrementAndGet, picker);
            } catch (ReflectiveOperationException failure) { throw new AssertionError(failure); }
            editor[0].load(new BackgroundDesign("COLORS", "#123456", "#234567", "#345678", ""));
            check(visible(editor[0], "colors") && !visible(editor[0], "imageRow"), "Color mode shows the wrong controls");
            check(pixel(editor[0],128,100)==0xFF123456,"Custom preview color is wrong");
            editor[0].load(new BackgroundDesign("GUI", "#123456", "#234567", "#345678", "background_audit"));
            check(!visible(editor[0], "colors") && visible(editor[0], "imageRow"), "GUI mode must hide the color controls");
            check(editor[0].design().image().equals("background_audit"),"GUI selection not retained");
            check(pixel(editor[0],128,100)==Color.GREEN.getRGB(),"Preview does not crop the full-book skin consistently");
            editor[0].load(new BackgroundDesign("DEFAULT", null,null,null,""));
            check(!visible(editor[0], "colors") && !visible(editor[0], "imageRow"), "Default mode must hide custom controls");
            check(editor[0].design().image().isEmpty(),"Reset left the old GUI image selected");
            check(pixel(editor[0],128,100)==0xFFFFF4D6,"Default preview changed");
            editor[0].setPreviewContent(() -> new BookBackgroundEditor.PreviewContent(
                    "Preview guide", java.util.List.of("General", "Advanced"), 0, 0, 2, true, true), graphics -> {
                graphics.setColor(Color.BLACK); graphics.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
                graphics.drawString("Live page content", 18, 60);
            });
            check(editor[0].previewDesignSize().width == 410, "Complete preview lost the sidebar");
            try {
                Field menu = BookBackgroundEditor.class.getDeclaredField("showMenu"); menu.setAccessible(true);
                ((JCheckBox)menu.get(editor[0])).doClick();
                check(!editor[0].design().showMenu() && editor[0].previewDesignSize().width == 256,
                        "Hidden menu did not resize the book preview");
                var stored = new fr.superbroche.mcreator.custombook.element.types.CustomBook(null);
                stored.setBookBackground(editor[0].design());
                stored = new com.google.gson.Gson().fromJson(new com.google.gson.Gson().toJson(stored), stored.getClass());
                check(!stored.isBookSidebarVisible(), "Menu visibility was not persisted");
                var component = editor[0].bookPreview(); component.setSize(700, 600);
                BufferedImage screenshot = new BufferedImage(700, 600, BufferedImage.TYPE_INT_ARGB);
                var g = screenshot.createGraphics(); component.paint(g); g.dispose();
                ImageIO.write(screenshot, "png", java.nio.file.Path.of("customization-preview-hidden.png").toFile());
                ((JCheckBox)menu.get(editor[0])).doClick();
                g = screenshot.createGraphics(); component.paint(g); g.dispose();
                ImageIO.write(screenshot, "png", java.nio.file.Path.of("customization-preview-visible.png").toFile());
            } catch (ReflectiveOperationException | java.io.IOException failure) { throw new AssertionError(failure); }
            try {
                Field page = BookBackgroundEditor.class.getDeclaredField("page"); page.setAccessible(true);
                ((JColor)page.get(editor[0])).setColor(Color.RED);
            } catch (ReflectiveOperationException failure) { throw new AssertionError(failure); }
        });
        SwingUtilities.invokeAndWait(() -> {});
        check(editor[0].design().page().equals("#FF0000") && edits.get()>0,"Native color selector does not report edits");
        System.out.println("NATIVE_BACKGROUND_UI_OK " + workspace.getWorkspaceSettings().getCurrentGenerator());
    }
    private static int pixel(BookBackgroundEditor editor,int x,int y) {
        BufferedImage target=new BufferedImage(270,330,BufferedImage.TYPE_INT_ARGB);
        var g=target.createGraphics();g.translate(5,5);editor.paintPage(g);g.dispose();return target.getRGB(x+5,y+5);
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static boolean visible(BookBackgroundEditor editor, String name) {
        try {
            Field field = BookBackgroundEditor.class.getDeclaredField(name); field.setAccessible(true);
            return ((JComponent)field.get(editor)).isVisible();
        } catch (ReflectiveOperationException failure) { throw new AssertionError(failure); }
    }
    private static final class TestMCreator extends MCreator {
        private TestMCreator(){super(null,null,false);}
        @Override protected MainMenuBar createMenuBar(){return null;}
        @Override protected MainToolBar createToolBar(){return null;}
        @Override protected JPanel createWorkspaceTabContent(){return null;}
        @Override protected void reloadWorkspaceTabContentsImpl(){}
    }
}
