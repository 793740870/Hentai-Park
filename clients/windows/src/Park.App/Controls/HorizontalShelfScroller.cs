using Microsoft.UI.Xaml;
using Microsoft.UI.Xaml.Controls;
using Park.App.Theme;
using Park.Core.Localization;

namespace Park.App.Controls;

/// <summary>
/// Reusable horizontal shelf container aligned with WINDOWS.md:
/// - Horizontal wheel and Shift+wheel, with ordinary wheel scrolling left to the page
/// - Subtle Left / Right boundary navigation arrow buttons appearing when scrollable
/// - Optional near-end callback for horizontal auto-pagination
/// </summary>
public sealed class HorizontalShelfScroller : Grid
{
    private readonly ScrollView _scrollViewer;
    private readonly Button _leftArrow;
    private readonly Button _rightArrow;
    private readonly string _shelfName;
    private double _lastNearEndScrollable = -1;

    public ScrollView ScrollViewer => _scrollViewer;

    public UIElement? ShelfContent
    {
        get => _scrollViewer.Content as UIElement;
        set
        {
            _scrollViewer.Content = value;
            _lastNearEndScrollable = -1;
            UpdateArrows();
        }
    }

    public event Action? NearEndReached;

    public HorizontalShelfScroller(string shelfName)
    {
        _shelfName = shelfName;
        HorizontalAlignment = HorizontalAlignment.Stretch;

        _scrollViewer = HorizontalStrip.Create(wheelHost: this);
        Children.Add(_scrollViewer);

        _leftArrow = CreateArrowButton("\uE76B", HorizontalAlignment.Left, () => PageBy(-0.78));
        _rightArrow = CreateArrowButton("\uE76C", HorizontalAlignment.Right, () => PageBy(0.78));
        // Keep paging controls outside the scrollable area, including over text-only cards.
        ColumnDefinitions.Add(new ColumnDefinition { Width = GridLength.Auto });
        ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(1, GridUnitType.Star) });
        ColumnDefinitions.Add(new ColumnDefinition { Width = GridLength.Auto });
        Grid.SetColumn(_leftArrow, 0);
        Grid.SetColumn(_scrollViewer, 1);
        Grid.SetColumn(_rightArrow, 2);
        _leftArrow.Margin = new Thickness(0, 0, 8, 0);
        _rightArrow.Margin = new Thickness(8, 0, 0, 0);
        Children.Add(_leftArrow);
        Children.Add(_rightArrow);

        _scrollViewer.ViewChanged += (_, _) =>
        {
            UpdateArrows();
            // Instant scrolls can change the offset without leaving Idle.
            if (_scrollViewer.State == ScrollingInteractionState.Idle) CheckNearEnd();
        };
        _scrollViewer.StateChanged += (_, _) =>
        {
            if (_scrollViewer.State == ScrollingInteractionState.Idle) CheckNearEnd();
        };
        _scrollViewer.SizeChanged += (_, _) => UpdateArrows();
        _scrollViewer.ExtentChanged += (_, _) => UpdateArrows();
        Loaded += (_, _) => DispatcherQueue.TryEnqueue(UpdateArrows);
    }

    public void ResetNearEndGuard()
    {
        _lastNearEndScrollable = -1;
        DispatcherQueue.TryEnqueue(CheckNearEnd);
    }

    private Button CreateArrowButton(string glyph, HorizontalAlignment alignment, Action onClick)
    {
        var c = ParkTheme.Current;
        var btn = new Button
        {
            Content = new FontIcon { Glyph = glyph, FontSize = 13, Foreground = c.OnSurface },
            Width = 44,
            Height = 44,
            Padding = new Thickness(0),
            CornerRadius = new CornerRadius(15),
            Background = ParkKit.AcrylicSurfaceBrush(),
            BorderBrush = c.OutlineVariant,
            BorderThickness = new Thickness(1),
            HorizontalAlignment = alignment,
            VerticalAlignment = VerticalAlignment.Center,
            Margin = new Thickness(alignment == HorizontalAlignment.Left ? 4 : 0, 0, alignment == HorizontalAlignment.Right ? 4 : 0, 0),
            Visibility = Visibility.Collapsed,
        };
        btn.Resources["ButtonBackgroundPointerOver"] = c.ContainerHighestPointerOver;
        btn.Resources["ButtonBackgroundPressed"] = c.ContainerHighestPressed;
        btn.Resources["ButtonForegroundPointerOver"] = c.OnSurface;
        btn.Resources["ButtonForegroundPressed"] = c.OnSurface;
        var label = L.Tr(alignment == HorizontalAlignment.Left ? "上一页" : "下一页");
        if (!string.IsNullOrWhiteSpace(_shelfName)) label += " · " + _shelfName;
        Microsoft.UI.Xaml.Automation.AutomationProperties.SetName(btn, label);
        ToolTipService.SetToolTip(btn, label);
        btn.Click += (_, _) => onClick();
        return btn;
    }

    private void PageBy(double viewportFraction)
    {
        if (_scrollViewer.ScrollableWidth <= 0) return;
        var step = Math.Max(180, _scrollViewer.ViewportWidth * Math.Abs(viewportFraction));
        var target = Math.Clamp(
            _scrollViewer.HorizontalOffset + (viewportFraction > 0 ? step : -step),
            0,
            _scrollViewer.ScrollableWidth);
        _scrollViewer.ScrollTo(target, 0);
    }

    private void UpdateArrows()
    {
        var canLeft = _scrollViewer.HorizontalOffset > 4;
        var canRight = _scrollViewer.ScrollableWidth > 4 &&
                       _scrollViewer.HorizontalOffset < _scrollViewer.ScrollableWidth - 4;
        var overflow = (canLeft || canRight) && _scrollViewer.ExtentWidth > ActualWidth + 4;
        // Move keyboard focus before the current button becomes unavailable at an endpoint.
        if (overflow && !canLeft && _leftArrow.FocusState == FocusState.Keyboard)
        {
            _rightArrow.IsEnabled = true;
            _rightArrow.Focus(FocusState.Keyboard);
        }
        if (overflow && !canRight && _rightArrow.FocusState == FocusState.Keyboard)
        {
            _leftArrow.IsEnabled = true;
            _leftArrow.Focus(FocusState.Keyboard);
        }
        _leftArrow.IsEnabled = canLeft;
        _rightArrow.IsEnabled = canRight;
        _leftArrow.Visibility = _rightArrow.Visibility = overflow ? Visibility.Visible : Visibility.Collapsed;
    }

    private void CheckNearEnd()
    {
        if (NearEndReached is null || !IsLoaded) return;
        if (_scrollViewer.ViewportWidth <= 0) return;
        var threshold = Math.Max(220, _scrollViewer.ViewportWidth * 0.5);
        var nearEnd = _scrollViewer.ScrollableWidth <= 1 ||
                      _scrollViewer.HorizontalOffset + _scrollViewer.ViewportWidth >= _scrollViewer.ExtentWidth - threshold;
        if (!nearEnd) return;
        if (Math.Abs(_scrollViewer.ScrollableWidth - _lastNearEndScrollable) < 1 && _scrollViewer.ScrollableWidth > 0)
            return;
        _lastNearEndScrollable = _scrollViewer.ScrollableWidth;
        NearEndReached.Invoke();
    }
}
