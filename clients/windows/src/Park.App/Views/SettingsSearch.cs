using Microsoft.UI.Xaml;
using Microsoft.UI.Xaml.Automation;
using Microsoft.UI.Xaml.Controls;
using Park.App.Theme;

namespace Park.App.Views;

public static partial class LibraryAndSettingsViews
{
    // Capture captions when building the page, before asynchronous data, logs and
    // saved values populate the controls. Filter wrappers, leaving editor state intact.
    private sealed class SettingsBlock
    {
        private readonly string _heading;
        private readonly List<(Border Row, Border? Divider, string Text)> _rows = [];
        internal FrameworkElement View { get; }

        internal SettingsBlock(string heading, IEnumerable<UIElement> rows, string? footer = null, TextBlock? status = null)
        {
            _heading = heading + "\n" + footer;
            var card = ParkKit.RowGroupCard(heading, rows, footer, (row, divider) =>
                _rows.Add((row, divider, Caption(row.Child))));
            View = status == null ? card : RelatedControls(card, status);
        }

        internal SettingsBlock(Expander expander)
        {
            View = expander;
            _heading = Caption(expander);
        }

        private static string Caption(object? value) => value switch
        {
            string label => label,
            TextBlock text => text.Text,
            TextBox input => Caption(input.Header) + "\n" + AutomationProperties.GetName(input),
            PasswordBox password => Caption(password.Header),
            ComboBox combo => Caption(combo.Header),
            ToggleSwitch toggle => Caption(toggle.Header),
            Expander expander => Caption(expander.Header),
            Panel panel => string.Join("\n", panel.Children.Select(Caption)),
            ContentControl control => Caption(control.Content),
            _ => "",
        };

        internal bool Filter(string term)
        {
            var all = _heading.Contains(term, StringComparison.CurrentCultureIgnoreCase);
            var any = false;
            foreach (var (row, divider, text) in _rows)
            {
                var match = all || text.Contains(term, StringComparison.CurrentCultureIgnoreCase);
                row.Visibility = match ? Visibility.Visible : Visibility.Collapsed;
                if (divider != null) divider.Visibility = match && any ? Visibility.Visible : Visibility.Collapsed;
                any |= match;
            }
            View.Visibility = all || any ? Visibility.Visible : Visibility.Collapsed;
            return all || any;
        }
    }

    private static StackPanel RelatedControls(params UIElement[] controls)
    {
        var group = new StackPanel { Spacing = 10 };
        foreach (var control in controls) group.Children.Add(control);
        return group;
    }
}
