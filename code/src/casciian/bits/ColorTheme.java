/*
 * Casciian - Java Text User Interface
 *
 * Written 2013-2025 by Autumn Lamonte
 *
 * To the extent possible under law, the author(s) have dedicated all
 * copyright and related and neighboring rights to this software to the
 * public domain worldwide. This software is distributed without any
 * warranty.
 *
 * You should have received a copy of the CC0 Public Domain Dedication along
 * with this software. If not, see
 * <http://creativecommons.org/publicdomain/zero/1.0/>.
 */
package casciian.bits;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.StringTokenizer;
import java.util.TreeMap;

/**
 * ColorTheme is a collection of colors keyed by string.
 *
 * <p>The default theme is the "clean" Charm-like scheme (see
 * {@link #setCleanTheme()}). The classic Borland/TurboVision-like palette is
 * available via {@link #setDefaultTheme()}.</p>
 */
public class ColorTheme {

    // ------------------------------------------------------------------------
    // Variables --------------------------------------------------------------
    // ------------------------------------------------------------------------

    /**
     * Which set of characters the theme should return for background fill.
     */
    public enum BackgroundCharacterSet {
        /**
         * Background defaults to a hatch (light shade), i.e. GraphicsChars.HATCH.
         */
        HATCH {
            @Override
            public char background() {
                return GraphicsChars.HATCH_LIGHT;
            }

            @Override
            public char light() {
                return GraphicsChars.HATCH_LIGHT;
            }

            @Override
            public char medium() {
                return GraphicsChars.HATCH_MEDIUM;
            }

            @Override
            public char dark() {
                return GraphicsChars.HATCH_DARK;
            }
        },

        /**
         * Background defaults to empty space. Light/medium/dark are available
         * as shade glyphs.
         */
        FILL {
            @Override
            public char background() {
                return GraphicsChars.BACKGROUND_FILL_EMPTY;
            }

            @Override
            public char light() {
                return GraphicsChars.BACKGROUND_FILL_LIGHT;
            }

            @Override
            public char medium() {
                return GraphicsChars.BACKGROUND_FILL_MEDIUM;
            }

            @Override
            public char dark() {
                return GraphicsChars.BACKGROUND_FILL_DARK;
            }
        };

        /**
         * @return the character used to draw the background (default fill)
         */
        public abstract char background();

        /**
         * @return the character used to draw the background, light shade
         */
        public abstract char light();

        /**
         * @return the character used to draw the background, medium shade
         */
        public abstract char medium();

        /**
         * @return the character used to draw the background, dark shade
         */
        public abstract char dark();
    }

    /**
     * The current theme colors.
     */
    private SortedMap<String, CellAttributes> colors;

    /**
     * Which set of characters to use for the background fill methods.
     */
    private BackgroundCharacterSet backgroundCharacterSet =
        BackgroundCharacterSet.FILL;

    /**
     * Width (in character cells) of the drop shadow drawn for windows/boxes.
     * Set to 0 to disable shadows entirely.
     */
    private int windowShadowWidth = 0;

    /**
     * Height (in character cells) of the drop shadow drawn for windows/boxes.
     * Set to 0 to disable shadows entirely.
     */
    private int windowShadowHeight = windowShadowWidth;

    // ------------------------------------------------------------------------
    // Constructors -----------------------------------------------------------
    // ------------------------------------------------------------------------

    /**
     * Public constructor sets the theme to the default.
     */
    @SuppressWarnings("this-escape")
    public ColorTheme() {
        colors = new TreeMap<String, CellAttributes>();
        setCleanTheme();
    }

    // ------------------------------------------------------------------------
    // ColorTheme -------------------------------------------------------------
    // ------------------------------------------------------------------------

    /**
     * 
     * @return the character used to draw the background
     */
    public final char getBackgroundCharacter() {
        return backgroundCharacterSet.background();
    }

    /**
     *
     * @return the character used to draw the background, light shade
     */
    public char getBackgroundCharacterLight() {
        return backgroundCharacterSet.light();
    }

    /**
     *
     * @return the character used to draw the background, medium shade
     */
    public char getBackgroundCharacterMedium() {
        return backgroundCharacterSet.medium();
    }

    /**
     *
     * @return the character used to draw the background, dark shade
     */
    public char getBackgroundCharacterDark() {
        return backgroundCharacterSet.dark();
    }

    /**
     * Set which background character set the theme should use.
     *
     * <p>In {@link BackgroundCharacterSet#HATCH} mode, the "background
     * character" is a visible hatch (light shade). In
     * {@link BackgroundCharacterSet#FILL} mode, the "background character" is
     * empty space.</p>
     *
     * @param backgroundCharacterSet which set to use
     */
    public void setBackgroundCharacterSet(
        final BackgroundCharacterSet backgroundCharacterSet) {

        if (backgroundCharacterSet == null) {
            throw new IllegalArgumentException("backgroundCharacterSet cannot be null");
        }
        this.backgroundCharacterSet = backgroundCharacterSet;
    }

    /**
     * Get which background character set the theme uses.
     *
     * @return the current background character set
     */
    public BackgroundCharacterSet getBackgroundCharacterSet() {
        return backgroundCharacterSet;
    }

    /**
     * Set the drop-shadow width (in cells) used by windows/boxes.
     *
     * @param windowShadowWidth width in cells, 0 disables shadows
     */
    public void setWindowShadowWidth(final int windowShadowWidth) {
        if (windowShadowWidth < 0) {
            throw new IllegalArgumentException("windowShadowWidth cannot be negative");
        }
        this.windowShadowWidth = windowShadowWidth;
        this.windowShadowHeight = windowShadowWidth;
    }

    /**
     * Get the drop-shadow width (in cells) used by windows/boxes.
     *
     * @return width in cells, 0 disables shadows
     */
    public int getWindowShadowWidth() {
        return windowShadowWidth;
    }

    /**
     * Set the drop-shadow height (in cells) used by windows/boxes.
     *
     * @param windowShadowHeight height in cells, 0 disables shadows
     */
    public void setWindowShadowHeight(final int windowShadowHeight) {
        if (windowShadowHeight < 0) {
            throw new IllegalArgumentException("windowShadowHeight cannot be negative");
        }
        this.windowShadowHeight = windowShadowHeight;
    }

    /**
     * Get the drop-shadow height (in cells) used by windows/boxes.
     *
     * @return height in cells, 0 disables shadows
     */
    public int getWindowShadowHeight() {
        return windowShadowHeight;
    }

    /**
     * Convenience: set both shadow width and height together.
     *
     * @param size size in cells, 0 disables shadows
     */
    public void setWindowShadowSize(final int size) {
        setWindowShadowWidth(size);
    }

    /**
     * Retrieve the CellAttributes for a named theme color.
     *
     * @param name theme color name, e.g. "twindow.border"
     * @return color associated with name, e.g. bold yellow on blue
     */
    public CellAttributes getColor(final String name) {
        CellAttributes attr = colors.get(name);
        return attr;
    }

    /**
     * Retrieve all the names in the theme.
     *
     * @return a list of names
     */
    public List<String> getColorNames() {
        Set<String> keys = colors.keySet();
        List<String> names = new ArrayList<String>(keys.size());
        names.addAll(keys);
        return names;
    }

    /**
     * Set the color for a named theme color.
     *
     * @param name theme color name, e.g. "twindow.border"
     * @param color the new color to associate with name, e.g. bold yellow on
     * blue
     */
    public void setColor(final String name, final CellAttributes color) {
        colors.put(name, color);
    }

    /**
     * Convenience helper to create a RGB CellAttributes instance.
     *
     * @param foreRgb foreground color as 0xRRGGBB
     * @param backRgb background color as 0xRRGGBB
     * @param bold bold flag
     * @return a new CellAttributes instance
     */
    private CellAttributes makeColorRGB(final int foreRgb, final int backRgb,
        final boolean bold) {

        final CellAttributes color = new CellAttributes();
        color.setForeColorRGB(foreRgb);
        color.setBackColorRGB(backRgb);
        color.setBold(bold);
        return color;
    }

    /**
     * Convenience helper to assign the same attributes to multiple theme keys.
     * Each key receives its own copy.
     *
     * @param color the attributes to copy
     * @param keys the theme keys to set
     */
    private void setColors(final CellAttributes color, final String... keys) {
        for (String key: keys) {
            colors.put(key, new CellAttributes(color));
        }
    }

    /**
     * Save the color theme mappings to an ASCII file.
     *
     * @param filename file to write to
     * @throws IOException if the I/O fails
     */
    public void save(final String filename) throws IOException {
        FileWriter file = new FileWriter(filename);
        for (String key: colors.keySet()) {
            CellAttributes color = getColor(key);
            file.write(String.format("%s = %s\n", key, color));
        }
        file.close();
    }

    /**
     * Read color theme mappings from an ASCII file.
     *
     * @param filename file to read from
     * @throws IOException if the I/O fails
     */
    public void load(final String filename) throws IOException {
        load(new FileReader(filename));
    }

    /**
     * Set a color based on a text string.  Color text string is of the form:
     * <code>[ bold ] [ blink ] { foreground on background }</code>
     *
     * @param key the color key string
     * @param text the text string
     */
    public void setColorFromString(final String key, final String text) {
        boolean bold = false;
        boolean blink = false;
        String foreColor;
        String backColor;
        String token;

        StringTokenizer tokenizer = new StringTokenizer(text);
        token = tokenizer.nextToken();

        if (token.toLowerCase().equals("rgb:")) {
            // Foreground
            int foreColorRGB = -1;
            try {
                String rgbText = tokenizer.nextToken();
                while (rgbText.startsWith("#")) {
                    rgbText = rgbText.substring(1);
                }
                foreColorRGB = Integer.parseInt(rgbText, 16);
            } catch (NumberFormatException e) {
                // Default to white on black
                foreColorRGB = 0xFFFFFF;
            }

            // "on"
            if (!tokenizer.nextToken().toLowerCase().equals("on")) {
                // Invalid line.
                return;
            }

            // Background
            int backColorRGB = -1;
            try {
                String rgbText = tokenizer.nextToken();
                while (rgbText.startsWith("#")) {
                    rgbText = rgbText.substring(1);
                }
                backColorRGB = Integer.parseInt(rgbText, 16);
            } catch (NumberFormatException e) {
                backColorRGB = 0;
            }

            CellAttributes color = new CellAttributes();
            color.setForeColorRGB(foreColorRGB);
            color.setBackColorRGB(backColorRGB);
            colors.put(key, color);
            return;
        }

        while (token.equals("bold")
            || token.equals("bright")
            || token.equals("blink")
        ) {
            if (token.equals("bold") || token.equals("bright")) {
                bold = true;
                token = tokenizer.nextToken();
            }
            if (token.equals("blink")) {
                blink = true;
                token = tokenizer.nextToken();
            }
        }

        // What's left is "blah on blah"
        foreColor = token.toLowerCase();

        if (!tokenizer.nextToken().toLowerCase().equals("on")) {
            // Invalid line.
            return;
        }
        backColor = tokenizer.nextToken().toLowerCase();

        CellAttributes color = new CellAttributes();
        if (bold) {
            color.setBold(true);
        }
        if (blink) {
            color.setBlink(true);
        }
        color.setForeColor(Color.getColor(foreColor));
        color.setBackColor(Color.getColor(backColor));
        colors.put(key, color);
    }

    /**
     * Read color theme mappings from a Reader.  The reader is closed at the
     * end.
     *
     * @param reader the reader to read from
     * @throws IOException if the I/O fails
     */
    public void load(final Reader reader) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(reader);
        String line = bufferedReader.readLine();
        for (; line != null; line = bufferedReader.readLine()) {
            // Look for lines that resemble:
            //     "key = blah on blah"
            //     "key = bold blah on blah"
            //     "key = blink bold blah on blah"
            //     "key = bold blink blah on blah"
            //     "key = blink blah on blah"
            if (line.indexOf('=') == -1) {
                // Invalid line.
                continue;
            }
            String key = line.substring(0, line.indexOf('=')).trim();
            String text = line.substring(line.indexOf('=') + 1);
            setColorFromString(key, text);
        }
        // All done.
        bufferedReader.close();
    }

    /**
     * Sets to defaults that resemble the Borland IDE colors.
     */
    public void setDefaultTheme() {
        colors.clear();
        CellAttributes color;

        // TWindow border
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("twindow.border", color);

        // TWindow background
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("twindow.background", color);

        // TWindow border - inactive
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("twindow.border.inactive", color);

        // TWindow background - inactive
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("twindow.background.inactive", color);

        // TWindow border - modal
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("twindow.border.modal", color);

        // TWindow background - modal
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("twindow.background.modal", color);

        // TWindow border - modal + inactive
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("twindow.border.modal.inactive", color);

        // TWindow background - modal + inactive
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("twindow.background.modal.inactive", color);

        // TWindow border - during window movement - modal
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("twindow.border.modal.windowmove", color);

        // TWindow border - during window movement
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("twindow.border.windowmove", color);

        // TWindow background - during window movement
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("twindow.background.windowmove", color);

        // TDesktop background
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tdesktop.background", color);

        // TButton text
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.GREEN);
        color.setBold(false);
        colors.put("tbutton.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.CYAN);
        color.setBackColor(Color.GREEN);
        color.setBold(true);
        colors.put("tbutton.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("tbutton.disabled", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.GREEN);
        color.setBold(true);
        colors.put("tbutton.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.GREEN);
        color.setBold(true);
        colors.put("tbutton.mnemonic.highlighted", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBold(true);
        colors.put("tbutton.mnemonic.pulse", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBold(true);
        colors.put("tbutton.pulse", color);

        // TLabel text
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tlabel", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tlabel.mnemonic", color);

        // TText text
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttext", color);

        // TField text
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tfield.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tfield.active", color);
        color = new CellAttributes();
        // Just a small bit of amber.
        color.setForeColorRGB(0x8A610D);
        colors.put("tfield.pulse", color);

        // TCheckBox
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tcheckbox.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tcheckbox.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tcheckbox.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tcheckbox.mnemonic.highlighted", color);
        color = new CellAttributes();
        // Just a small bit of amber.
        color.setForeColorRGB(0x8A610D);
        colors.put("tcheckbox.pulse", color);

        // TComboBox
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tcombobox.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tcombobox.active", color);

        // TSpinner
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tspinner.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tspinner.active", color);

        // TCalendar
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tcalendar.background", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tcalendar.day", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tcalendar.day.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tcalendar.arrow", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tcalendar.title", color);

        // TPanel border
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        colors.put("tpanel.border", color);

        // TRadioButton
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tradiobutton.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tradiobutton.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tradiobutton.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tradiobutton.mnemonic.highlighted", color);
        color = new CellAttributes();
        // Just a small bit of amber.
        color.setForeColorRGB(0x8A610D);
        colors.put("tradiobutton.pulse", color);

        // TRadioGroup
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tradiogroup.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tradiogroup.active", color);

        // TMenu
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tmenu", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.GREEN);
        color.setBold(false);
        colors.put("tmenu.highlighted", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tmenu.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.GREEN);
        color.setBold(false);
        colors.put("tmenu.mnemonic.highlighted", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("tmenu.disabled", color);

        // TProgressBar
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tprogressbar.complete", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tprogressbar.incomplete", color);

        // THScroller / TVScroller
        color = new CellAttributes();
        color.setForeColor(Color.CYAN);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tscroller.bar", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tscroller.arrows", color);

        // TTreeView
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttreeview", color);
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("ttreeview.expandbutton", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("ttreeview.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttreeview.unreadable", color);
        color = new CellAttributes();
        // color.setForeColor(Color.BLACK);
        // color.setBackColor(Color.BLUE);
        // color.setBold(true);
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttreeview.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("ttreeview.selected.inactive", color);

        // TList
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tlist", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tlist.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tlist.unreadable", color);
        color = new CellAttributes();
        // color.setForeColor(Color.BLACK);
        // color.setBackColor(Color.BLUE);
        // color.setBold(true);
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tlist.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tlist.selected.inactive", color);

        // TStatusBar
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tstatusbar.text", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tstatusbar.button", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tstatusbar.selected", color);

        // TEditor
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("teditor", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("teditor.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("teditor.margin", color);

        // TTable
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttable.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("ttable.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("ttable.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("ttable.label", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("ttable.label.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttable.border", color);

        // TSplitPane
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tsplitpane", color);

        // THelpWindow border - during window movement
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.windowmove", color);

        // THelpWindow border
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.border", color);

        // THelpWindow background
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.background", color);

        // THelpWindow text
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("thelpwindow.text", color);

        // THelpWindow link
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("thelpwindow.link", color);

        // THelpWindow link - active
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.link.active", color);
    }
    /**
     * Sets to defaults that is clean.
     */
    public void setCleanTheme() {
        colors.clear();
        // --------------------------------------------------------------------
        // Windows / desktop ---------------------------------------------------
        // --------------------------------------------------------------------

        // Charm-ish palette (dark base + magenta/cyan accents)
        final int bg = 0x0B0F19;
        final int surface = 0x111827;
        final int surface2 = 0x1F2937;
        final int fg = 0xE5E7EB;
        final int fgMuted = 0x9CA3AF;
        final int pink = 0xFF5C8A;
        final int cyan = 0x5FD7FF;
        final int purple = 0xA78BFA;
        final int green = 0x34D399;
        final int red = 0xFB7185;
        final int yellow = 0xFBBF24;

        final CellAttributes twBorder = makeColorRGB(cyan, surface, true);
        final CellAttributes twBorderInactive = makeColorRGB(fgMuted, surface, false);
        final CellAttributes twBackground = makeColorRGB(fg, surface, false);
        final CellAttributes twBorderModal = makeColorRGB(pink, surface2, true);
        final CellAttributes twBorderModalInactive = makeColorRGB(fgMuted, surface2, false);
        final CellAttributes twBackgroundModal = makeColorRGB(fg, surface2, false);
        final CellAttributes twBorderWindowmoveModal = makeColorRGB(purple, surface2, true);
        final CellAttributes twBorderWindowmove = makeColorRGB(purple, surface, true);
        final CellAttributes twBackgroundWindowmove = makeColorRGB(fg, surface, false);

        setColors(twBorder, "twindow.border");
        setColors(twBorderInactive, "twindow.border.inactive");
        setColors(twBackground, "twindow.background", "twindow.background.inactive");
        setColors(twBorderModal, "twindow.border.modal");
        setColors(twBorderModalInactive, "twindow.border.modal.inactive");
        setColors(twBackgroundModal, "twindow.background.modal", "twindow.background.modal.inactive");
        setColors(twBorderWindowmoveModal, "twindow.border.modal.windowmove");
        setColors(twBorderWindowmove, "twindow.border.windowmove");
        setColors(twBackgroundWindowmove, "twindow.background.windowmove");

        final CellAttributes desktopBackground = makeColorRGB(fgMuted, bg, false);
        setColors(desktopBackground, "tdesktop.background");

        // --------------------------------------------------------------------
        // Buttons / labels / text --------------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes tbuttonInactive = makeColorRGB(fg, surface2, false);
        final CellAttributes tbuttonActive = makeColorRGB(bg, cyan, true);
        final CellAttributes tbuttonDisabled = makeColorRGB(fgMuted, surface2, false);
        final CellAttributes tbuttonMnemonic = makeColorRGB(yellow, surface2, true);
        final CellAttributes tbuttonPulse = makeColorRGB(pink, surface2, true);
        setColors(tbuttonInactive, "tbutton.inactive");
        setColors(tbuttonActive, "tbutton.active");
        setColors(tbuttonDisabled, "tbutton.disabled");
        setColors(tbuttonMnemonic, "tbutton.mnemonic", "tbutton.mnemonic.highlighted");
        setColors(tbuttonPulse, "tbutton.mnemonic.pulse", "tbutton.pulse");

        final CellAttributes tlabel = makeColorRGB(fg, bg, true);
        final CellAttributes tlabelMnemonic = makeColorRGB(pink, bg, true);
        setColors(tlabel, "tlabel");
        setColors(tlabelMnemonic, "tlabel.mnemonic");

        final CellAttributes ttext = makeColorRGB(fg, bg, false);
        setColors(ttext, "ttext");

        // --------------------------------------------------------------------
        // Fields --------------------------------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes tfieldInactive = makeColorRGB(fg, surface2, false);
        final CellAttributes tfieldActive = makeColorRGB(fg, surface, false);
        setColors(tfieldInactive, "tfield.inactive");
        setColors(tfieldActive, "tfield.active");

        final CellAttributes tfieldPulse = new CellAttributes();
        // Just a small bit of amber.
        tfieldPulse.setForeColorRGB(0x8A610D);
        setColors(tfieldPulse, "tfield.pulse");

        // --------------------------------------------------------------------
        // Checkboxes / radio --------------------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes tcheckboxInactive = makeColorRGB(fg, bg, false);
        final CellAttributes tcheckboxActive = makeColorRGB(bg, cyan, true);
        final CellAttributes tcheckboxMnemonic = makeColorRGB(pink, bg, true);
        final CellAttributes tcheckboxMnemonicHighlighted = makeColorRGB(bg, pink, true);
        setColors(tcheckboxInactive, "tcheckbox.inactive");
        setColors(tcheckboxActive, "tcheckbox.active");
        setColors(tcheckboxMnemonic, "tcheckbox.mnemonic");
        setColors(tcheckboxMnemonicHighlighted, "tcheckbox.mnemonic.highlighted");

        final CellAttributes tcheckboxPulse = new CellAttributes();
        // Just a small bit of amber.
        tcheckboxPulse.setForeColorRGB(0x8A610D);
        setColors(tcheckboxPulse, "tcheckbox.pulse");

        final CellAttributes tradiobuttonInactive = makeColorRGB(fg, bg, false);
        final CellAttributes tradiobuttonActive = makeColorRGB(bg, cyan, true);
        final CellAttributes tradiobuttonMnemonic = makeColorRGB(pink, bg, true);
        final CellAttributes tradiobuttonMnemonicHighlighted = makeColorRGB(bg, pink, true);
        setColors(tradiobuttonInactive, "tradiobutton.inactive");
        setColors(tradiobuttonActive, "tradiobutton.active");
        setColors(tradiobuttonMnemonic, "tradiobutton.mnemonic");
        setColors(tradiobuttonMnemonicHighlighted, "tradiobutton.mnemonic.highlighted");

        final CellAttributes tradiobuttonPulse = new CellAttributes();
        // Just a small bit of amber.
        tradiobuttonPulse.setForeColorRGB(0x8A610D);
        setColors(tradiobuttonPulse, "tradiobutton.pulse");

        final CellAttributes tradiogroupInactive = makeColorRGB(fg, bg, false);
        final CellAttributes tradiogroupActive = makeColorRGB(fg, bg, true);
        setColors(tradiogroupInactive, "tradiogroup.inactive");
        setColors(tradiogroupActive, "tradiogroup.active");

        // --------------------------------------------------------------------
        // Combo / spinner / calendar -----------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes tcomboboxInactive = makeColorRGB(fg, surface2, false);
        final CellAttributes tcomboboxActive = makeColorRGB(fg, surface, false);
        setColors(tcomboboxInactive, "tcombobox.inactive");
        setColors(tcomboboxActive, "tcombobox.active");

        final CellAttributes tspinnerInactive = makeColorRGB(fg, surface2, false);
        final CellAttributes tspinnerActive = makeColorRGB(fg, surface, false);
        setColors(tspinnerInactive, "tspinner.inactive");
        setColors(tspinnerActive, "tspinner.active");

        final CellAttributes tcalendarBase = makeColorRGB(fg, bg, false);
        final CellAttributes tcalendarDaySelected = makeColorRGB(bg, cyan, true);
        final CellAttributes tcalendarArrow = makeColorRGB(cyan, bg, true);
        final CellAttributes tcalendarTitle = makeColorRGB(fg, bg, true);
        setColors(tcalendarBase, "tcalendar.background", "tcalendar.day");
        setColors(tcalendarDaySelected, "tcalendar.day.selected");
        setColors(tcalendarArrow, "tcalendar.arrow");
        setColors(tcalendarTitle, "tcalendar.title");

        // --------------------------------------------------------------------
        // Panels / split panes ------------------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes tpanelBorder = makeColorRGB(fgMuted, bg, false);
        setColors(tpanelBorder, "tpanel.border");

        final CellAttributes tsplitpane = makeColorRGB(fgMuted, bg, false);
        setColors(tsplitpane, "tsplitpane");

        // --------------------------------------------------------------------
        // Menus / progress / scrollers ---------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes tmenu = makeColorRGB(fg, surface2, false);
        final CellAttributes tmenuHighlighted = makeColorRGB(bg, cyan, true);
        final CellAttributes tmenuMnemonic = makeColorRGB(pink, surface2, true);
        final CellAttributes tmenuMnemonicHighlighted = makeColorRGB(bg, cyan, true);
        final CellAttributes tmenuDisabled = makeColorRGB(fgMuted, surface2, false);
        setColors(tmenu, "tmenu");
        setColors(tmenuHighlighted, "tmenu.highlighted");
        setColors(tmenuMnemonic, "tmenu.mnemonic");
        setColors(tmenuMnemonicHighlighted, "tmenu.mnemonic.highlighted");
        setColors(tmenuDisabled, "tmenu.disabled");

        final CellAttributes tprogressbarComplete = makeColorRGB(bg, cyan, true);
        final CellAttributes tprogressbarIncomplete = makeColorRGB(fgMuted, surface2, false);
        setColors(tprogressbarComplete, "tprogressbar.complete");
        setColors(tprogressbarIncomplete, "tprogressbar.incomplete");

        final CellAttributes tscrollerBar = makeColorRGB(fgMuted, bg, false);
        final CellAttributes tscrollerArrows = makeColorRGB(cyan, bg, true);
        setColors(tscrollerBar, "tscroller.bar");
        setColors(tscrollerArrows, "tscroller.arrows");

        // --------------------------------------------------------------------
        // Tree view / list ----------------------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes ttreeview = makeColorRGB(fg, bg, false);
        final CellAttributes ttreeviewExpand = makeColorRGB(green, bg, true);
        final CellAttributes ttreeviewSelected = makeColorRGB(bg, cyan, true);
        final CellAttributes ttreeviewUnreadable = makeColorRGB(red, bg, true);
        final CellAttributes ttreeviewInactive = makeColorRGB(fgMuted, bg, false);
        final CellAttributes ttreeviewSelectedInactive = makeColorRGB(bg, fgMuted, false);
        setColors(ttreeview, "ttreeview");
        setColors(ttreeviewExpand, "ttreeview.expandbutton");
        setColors(ttreeviewSelected, "ttreeview.selected");
        setColors(ttreeviewUnreadable, "ttreeview.unreadable");
        setColors(ttreeviewInactive, "ttreeview.inactive");
        setColors(ttreeviewSelectedInactive, "ttreeview.selected.inactive");

        final CellAttributes tlist = makeColorRGB(fg, bg, false);
        final CellAttributes tlistSelected = makeColorRGB(bg, cyan, true);
        final CellAttributes tlistSelectedInactive = makeColorRGB(bg, fgMuted, false);
        setColors(tlist, "tlist", "tlist.inactive");
        setColors(tlistSelected, "tlist.selected", "tlist.unreadable");
        setColors(tlistSelectedInactive, "tlist.selected.inactive");

        // --------------------------------------------------------------------
        // Status bar / editor / table ----------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes tstatusbarText = makeColorRGB(fg, surface2, false);
        final CellAttributes tstatusbarButton = makeColorRGB(cyan, surface2, true);
        final CellAttributes tstatusbarSelected = makeColorRGB(bg, cyan, true);
        setColors(tstatusbarText, "tstatusbar.text");
        setColors(tstatusbarButton, "tstatusbar.button");
        setColors(tstatusbarSelected, "tstatusbar.selected");

        final CellAttributes teditor = makeColorRGB(fg, bg, false);
        final CellAttributes teditorSelected = makeColorRGB(bg, cyan, true);
        final CellAttributes teditorMargin = makeColorRGB(fgMuted, bg, false);
        setColors(teditor, "teditor");
        setColors(teditorSelected, "teditor.selected");
        setColors(teditorMargin, "teditor.margin");

        final CellAttributes ttableInactive = makeColorRGB(fg, bg, false);
        final CellAttributes ttableActive = makeColorRGB(fg, bg, false);
        final CellAttributes ttableSelected = makeColorRGB(bg, cyan, true);
        final CellAttributes ttableLabel = makeColorRGB(fgMuted, bg, false);
        final CellAttributes ttableLabelSelected = makeColorRGB(fg, bg, true);
        final CellAttributes ttableBorder = makeColorRGB(fgMuted, bg, false);
        setColors(ttableInactive, "ttable.inactive");
        setColors(ttableActive, "ttable.active");
        setColors(ttableSelected, "ttable.selected");
        setColors(ttableLabel, "ttable.label");
        setColors(ttableLabelSelected, "ttable.label.selected");
        setColors(ttableBorder, "ttable.border");

        // --------------------------------------------------------------------
        // Help window ---------------------------------------------------------
        // --------------------------------------------------------------------

        final CellAttributes thelpwindowBorder = makeColorRGB(cyan, surface2, true);
        final CellAttributes thelpwindowBackground = makeColorRGB(fg, surface2, false);
        final CellAttributes thelpwindowText = makeColorRGB(fg, bg, false);
        final CellAttributes thelpwindowLink = makeColorRGB(yellow, bg, true);
        final CellAttributes thelpwindowLinkActive = makeColorRGB(bg, cyan, true);
        setColors(thelpwindowBorder, "thelpwindow.windowmove", "thelpwindow.border");
        setColors(thelpwindowBackground, "thelpwindow.background");
        setColors(thelpwindowText, "thelpwindow.text");
        setColors(thelpwindowLink, "thelpwindow.link");
        setColors(thelpwindowLinkActive, "thelpwindow.link.active");
    }

    /**
     * Set the theme to femme.  I love pink.  You can too!  💗
     */
    public void setFemme() {
        setDefaultTheme();
        final int pink = 0xf7a8b8;
        final int blue = 0x55cdfc;
        final int pink2 = 0xd77888;

        for (String key: colors.keySet()) {
            CellAttributes color = colors.get(key);

            Color fg = color.getForeColor();
            Color bg = color.getBackColor();
            boolean bold = color.isBold();
            if (bg.equals(Color.WHITE) && fg.equals(Color.BLACK)) {
                color.setForeColor(Color.MAGENTA);
                color.setBackColorRGB(pink);
            } else if (bg.equals(Color.WHITE) && fg.equals(Color.WHITE)) {
                color.setForeColor(Color.MAGENTA);
                color.setBackColorRGB(pink);
                color.setBold(true);
            } else if (bg.equals(Color.WHITE) && fg.equals(Color.WHITE)) {
                color.setForeColorRGB(blue);
                color.setBackColorRGB(pink);
                color.setBold(true);
            } else if (bg.equals(Color.WHITE) && fg.equals(Color.GREEN)) {
                color.setForeColor(Color.BLUE);
                color.setBackColor(Color.BLACK);
                color.setBold(true);
            } else if (bg.equals(Color.WHITE) && fg.equals(Color.RED)) {
                color.setForeColorRGB(blue);
                color.setBackColorRGB(pink);
                color.setBold(true);
            } else if (bg.equals(Color.BLUE) && fg.equals(Color.CYAN)) {
                color.setForeColor(Color.RED);
                color.setBackColor(Color.MAGENTA);
                color.setBold(true);
            } else if (fg.equals(Color.BLUE) && bg.equals(Color.CYAN)) {
                color.setForeColor(Color.MAGENTA);
                color.setBackColor(Color.RED);
                color.setBold(true);
            } else if (bg.equals(Color.BLUE)) {
                color.setBackColor(Color.BLACK);
            } else if (bg.equals(Color.GREEN)) {
                color.setBackColor(Color.CYAN);
            } else if (fg.equals(Color.WHITE) && bold) {
                color.setForeColor(Color.RED);
            }

            colors.put(key, color);
        }

        CellAttributes color;
        color = new CellAttributes();
        color.setForeColor(Color.MAGENTA);
        color.setBackColorRGB(pink2);
        color.setBold(false);
        colors.put("twindow.background", color);
        colors.put("twindow.background.inactive", color);
        colors.put("twindow.background.modal", color);
        colors.put("twindow.background.modal.inactive", color);
        colors.put("twindow.background.windowmove", color);

        color = new CellAttributes();
        color.setForeColor(Color.MAGENTA);
        color.setBold(true);
        colors.put("twindow.border", color);
        colors.put("twindow.border.inactive", color);
        colors.put("twindow.border.modal", color);
        colors.put("twindow.border.modal.inactive", color);

        color = new CellAttributes();
        color.setForeColorRGB(blue);
        colors.put("twindow.border.windowmove", color);
        colors.put("twindow.border.modal.windowmove", color);

        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBold(true);
        color.setBackColorRGB(pink);
        colors.put("tbutton.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColorRGB(pink);
        colors.put("tbutton.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBold(true);
        color = new CellAttributes();
        color.setForeColorRGB(blue);
        color.setBold(true);
        color.setBackColorRGB(pink);
        colors.put("tbutton.mnemonic.highlighted", color);
        color = new CellAttributes();
        color.setForeColorRGB(blue);
        color.setBold(true);
        color.setBackColorRGB(pink);
        colors.put("tbutton.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        colors.put("tbutton.pulse", color);
        color = new CellAttributes();
        color.setForeColorRGB(blue);
        color.setBold(true);
        colors.put("tbutton.mnemonic.pulse", color);

        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColorRGB(pink2);
        color.setBold(true);
        colors.put("tprogressbar.complete", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColorRGB(pink2);
        color.setBold(false);
        colors.put("tprogressbar.incomplete", color);

        color = new CellAttributes();
        color.setForeColor(Color.MAGENTA);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tpanel.border", color);

        color = new CellAttributes();
        color.setForeColor(Color.MAGENTA);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tradiogroup.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.MAGENTA);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tradiobutton.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.MAGENTA);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tcheckbox.active", color);
    }

    /**
     * Sets to colors that resemble the "Custom" colors of Qmodem 5.0.
     */
    public void setQmodem5() {
        CellAttributes color;

        // TWindow border
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("twindow.border", color);

        // TWindow background
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        colors.put("twindow.background", color);

        // TWindow border - inactive
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("twindow.border.inactive", color);

        // TWindow background - inactive
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        colors.put("twindow.background.inactive", color);

        // TWindow border - modal
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("twindow.border.modal", color);

        // TWindow background - modal
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("twindow.background.modal", color);

        // TWindow border - modal + inactive
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("twindow.border.modal.inactive", color);

        // TWindow background - modal + inactive
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("twindow.background.modal.inactive", color);

        // TWindow border - during window movement - modal
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("twindow.border.modal.windowmove", color);

        // TWindow border - during window movement
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("twindow.border.windowmove", color);

        // TWindow background - during window movement
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("twindow.background.windowmove", color);

        // TDesktop background
        color = new CellAttributes();
        color.setForeColor(Color.CYAN);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tdesktop.background", color);

        // TButton text
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.GREEN);
        color.setBold(false);
        colors.put("tbutton.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.CYAN);
        color.setBackColor(Color.GREEN);
        color.setBold(true);
        colors.put("tbutton.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("tbutton.disabled", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.GREEN);
        color.setBold(true);
        colors.put("tbutton.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.GREEN);
        color.setBold(true);
        colors.put("tbutton.mnemonic.highlighted", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBold(true);
        colors.put("tbutton.mnemonic.pulse", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBold(true);
        colors.put("tbutton.pulse", color);

        // TLabel text
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tlabel", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tlabel.mnemonic", color);

        // TText text
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttext", color);

        // TField text
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tfield.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tfield.active", color);
        color = new CellAttributes();
        // Just a small bit of amber.
        color.setForeColorRGB(0x8A610D);
        colors.put("tfield.pulse", color);

        // TCheckBox
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tcheckbox.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tcheckbox.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tcheckbox.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tcheckbox.mnemonic.highlighted", color);
        color = new CellAttributes();
        // Just a small bit of amber.
        color.setForeColorRGB(0x8A610D);
        colors.put("tcheckbox.pulse", color);

        // TComboBox
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tcombobox.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tcombobox.active", color);

        // TSpinner
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tspinner.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tspinner.active", color);

        // TCalendar
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tcalendar.background", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tcalendar.day", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tcalendar.day.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tcalendar.arrow", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tcalendar.title", color);

        // TPanel border
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("tpanel.border", color);

        // TRadioButton
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tradiobutton.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tradiobutton.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tradiobutton.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.BLACK);
        color.setBold(true);
        colors.put("tradiobutton.mnemonic.highlighted", color);
        color = new CellAttributes();
        // Just a small bit of amber.
        color.setForeColorRGB(0x8A610D);
        colors.put("tradiobutton.pulse", color);

        // TRadioGroup
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tradiogroup.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("tradiogroup.active", color);

        // TMenu
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tmenu", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.GREEN);
        color.setBold(false);
        colors.put("tmenu.highlighted", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tmenu.mnemonic", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.GREEN);
        color.setBold(false);
        colors.put("tmenu.mnemonic.highlighted", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(true);
        colors.put("tmenu.disabled", color);

        // TProgressBar
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("tprogressbar.complete", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tprogressbar.incomplete", color);

        // THScroller / TVScroller
        color = new CellAttributes();
        color.setForeColor(Color.CYAN);
        color.setBackColor(Color.BLACK);
        color.setBold(false);
        colors.put("tscroller.bar", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tscroller.arrows", color);

        // TTreeView
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttreeview", color);
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("ttreeview.expandbutton", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("ttreeview.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttreeview.unreadable", color);
        color = new CellAttributes();
        // color.setForeColor(Color.BLACK);
        // color.setBackColor(Color.BLUE);
        // color.setBold(true);
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttreeview.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("ttreeview.selected.inactive", color);

        // TList
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tlist", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tlist.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("tlist.unreadable", color);
        color = new CellAttributes();
        // color.setForeColor(Color.BLACK);
        // color.setBackColor(Color.BLUE);
        // color.setBold(true);
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tlist.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tlist.selected.inactive", color);

        // TStatusBar
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tstatusbar.text", color);
        color = new CellAttributes();
        color.setForeColor(Color.RED);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("tstatusbar.button", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tstatusbar.selected", color);

        // TEditor
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("teditor", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("teditor.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("teditor.margin", color);

        // TTable
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttable.inactive", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.CYAN);
        color.setBold(false);
        colors.put("ttable.active", color);
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("ttable.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLACK);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("ttable.label", color);
        color = new CellAttributes();
        color.setForeColor(Color.BLUE);
        color.setBackColor(Color.WHITE);
        color.setBold(false);
        colors.put("ttable.label.selected", color);
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("ttable.border", color);

        // TSplitPane
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("tsplitpane", color);

        // THelpWindow border - during window movement
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.windowmove", color);

        // THelpWindow border
        color = new CellAttributes();
        color.setForeColor(Color.GREEN);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.border", color);

        // THelpWindow background
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.background", color);

        // THelpWindow text
        color = new CellAttributes();
        color.setForeColor(Color.WHITE);
        color.setBackColor(Color.BLUE);
        color.setBold(false);
        colors.put("thelpwindow.text", color);

        // THelpWindow link
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.BLUE);
        color.setBold(true);
        colors.put("thelpwindow.link", color);

        // THelpWindow link - active
        color = new CellAttributes();
        color.setForeColor(Color.YELLOW);
        color.setBackColor(Color.CYAN);
        color.setBold(true);
        colors.put("thelpwindow.link.active", color);

    }

    /**
     * Make human-readable description of this Cell.
     *
     * @return displayable String
     */
    @Override
    public String toString() {
        return colors.toString();
    }

    public boolean buttonShadow() {
        return false;
    }

}
