import com.google.gson.Gson;
import fr.superbroche.mcreator.custombook.element.types.CustomBook;
import fr.superbroche.mcreator.custombook.element.types.CustomBook.BackgroundDesign;
import freemarker.ext.beans.BeansWrapperBuilder;
import freemarker.template.Configuration;
import java.io.StringWriter;
import java.nio.file.*;

/** Old-book migration, persistence, invalid-resource input and every packaged renderer. */
public final class BookBackgroundTest {
    public static void main(String[] args) throws Exception {
        Gson gson = new Gson();
        CustomBook old = gson.fromJson("{\"bookTitle\":\"Old book\"}", CustomBook.class);
        check(old.getBookBackgroundMode().equals("DEFAULT"), "Old books changed background");
        old.bookBackgroundMode = null; old.bookPageColor = "invalid";
        check(old.getBookBackgroundMode().equals("DEFAULT") && old.getBookPageColor().equals("#FFF4D6"), "Damaged settings have no fallback");
        CustomBook book = TemplateRenderTest.representativeBook();
        for (String mode : new String[]{"DEFAULT", "COLORS", "GUI"}) {
            book.setBookBackground(new BackgroundDesign(mode, "#123abc", "#234567", "#ABCDEF", "screens/my_background"));
            CustomBook restored = gson.fromJson(gson.toJson(book), CustomBook.class);
            check(restored.getBookBackgroundMode().equals(mode), "Mode lost on reload");
            check(restored.getBookPageColor().equals("#123ABC"), "Color lost on reload");
            check(restored.getBookBackgroundImage().equals("screens/my_background"), "Texture reference lost on reload");
            Path root = Path.of(System.getProperty("custombook.pluginRoot"));
            try (var profiles = Files.list(root)) {
                for (Path profile : profiles.filter(p -> Files.exists(p.resolve("custombook.definition.yaml"))).toList()) {
                    Configuration config = new Configuration(Configuration.VERSION_2_3_31);
                    config.setDirectoryForTemplateLoading(profile.resolve("templates/custombook").toFile());
                    var wrapper = new BeansWrapperBuilder(Configuration.VERSION_2_3_31); wrapper.setExposeFields(true);
                    config.setObjectWrapper(wrapper.build());
                    var model = TemplateRenderTest.baseModel(); model.put("data", restored);
                    StringWriter out = new StringWriter(); config.getTemplate("screen.java.ftl").process(model, out);
                    String screen = out.toString();
                    check(!screen.contains("${"), "Background left unresolved template code");
                    if (mode.equals("GUI")) {
                        check(screen.contains("\"screens/my_background\", \"SCREEN\", startX, sideY, CONTENT_W, PAGE_H"), "GUI skin was not rendered across the book: " + profile);
                        check(screen.contains("BOOK_BACKGROUND_IMAGE = true") && screen.contains("if (!BOOK_BACKGROUND_IMAGE)"), "Category panel covers GUI skin");
                    } else if (mode.equals("COLORS")) check(screen.contains("\"#123ABC\""), "Custom page color not generated");
                    else check(!screen.contains("\"#123ABC\""), "Default mode applies inactive custom colors");
                }
            }
        }
        check(new BackgroundDesign("GUI", null, null, null, "../escape").image().isEmpty(), "Unsafe image path accepted");
        check(new BackgroundDesign("bad", null, null, null, "ns:screens/skin").mode().equals("DEFAULT"), "Unknown mode accepted");
        System.out.println("BOOK_BACKGROUND_OK migration, persistence, colors, GUI skins and every packaged profile");
    }
    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
}
