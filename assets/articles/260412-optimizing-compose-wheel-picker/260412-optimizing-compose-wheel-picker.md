---
title: "graphicsLayer — Vũ khí chống Recomposition trong Jetpack Compose"
slug: graphicslayer-chong-recomposition-jetpack-compose
description: "Cách dùng graphicsLayer để đưa visual effects xuống draw phase, loại bỏ hoàn toàn recomposition trong scroll-driven animations. Case study từ production WheelPicker."
keywords:
  - graphicsLayer jetpack compose
  - compose recomposition optimization
  - compose draw phase
  - compose animation performance
  - compose lazycolumn scroll optimization
  - android compose graphicsLayer tutorial
schema: Article
author: Dan Tran
date: 2026-04-12
---

# graphicsLayer — Vũ khí chống Recomposition trong Jetpack Compose

Compose chạy qua 3 phase: **Composition → Layout → Draw**. Phần lớn animation code mặc định chạy ở Composition phase — mỗi frame thay đổi đều trigger recomposition. `graphicsLayer` cho phép bạn đẩy visual effects xuống **Draw phase**, nơi thay đổi chỉ redraw mà không recompose hay relayout.

Bài viết này giải thích khi nào và cách dùng `graphicsLayer` để tối ưu performance, minh họa qua case study WheelPicker thực tế.

---

## Compose 3 Phases và vấn đề Performance

```
Composition  →  Layout  →  Draw
(tạo UI tree)  (đo/xếp)  (vẽ pixel)
     ↑                        ↑
  animateXAsState          graphicsLayer
  (costly — mỗi frame      (cheap — chỉ redraw,
   recompose cả tree)       skip 2 phases trước)
```

Khi bạn dùng `animateFloatAsState` hay `animateColorAsState`, giá trị mới tạo ra **State change** → Compose phải chạy lại Composition + Layout + Draw. Với `graphicsLayer`, bạn chỉ tốn Draw.

---

## graphicsLayer làm được gì?

Trong lambda `graphicsLayer`, bạn truy cập trực tiếp các transform properties:

| Property | Mô tả |
|----------|-------|
| `scaleX`, `scaleY` | Thu phóng |
| `alpha` | Độ mờ |
| `translationX`, `translationY` | Dịch chuyển |
| `rotationX`, `rotationY`, `rotationZ` | Xoay 3D |
| `shadowElevation` | Bóng đổ |
| `clip`, `shape` | Crop theo hình |

Thay đổi bất kỳ property nào ở đây → **chỉ redraw**, không recompose.

---

## Case Study: WheelPicker — Từ 25+ xuống 0 Recompositions/frame

### Vấn đề

Một time picker dạng scroll wheel, items ở center lớn và rõ, items xa center nhỏ và mờ dần. Code ban đầu:

```kotlin
var centerIndex by remember { mutableIntStateOf(initialIndex) }

// State change mỗi scroll frame → recompose toàn bộ LazyColumn
LaunchedEffect(listState) {
    snapshotFlow { listState.firstVisibleItemIndex }
        .collectLatest { centerIndex = it }
}

items(items.size) { index ->
    val isCenter = centerIndex == index
    // 3 animation states per item × 5 visible items = 15 recomposition triggers/frame
    val fontSize by animateFloatAsState(if (isCenter) 32f else 15f)
    val fontWeight by animateFloatAsState(if (isCenter) 700f else 350f)
    val color by animateColorAsState(if (isCenter) Purple600 else Grey400)
}
```

**Chi phí mỗi scroll frame:** ~25+ recompositions — `centerIndex` state change cascade + 15 `Animatable` triggers + offscreen compositing buffer.

### Giải pháp: Chuyển hết vào graphicsLayer

```kotlin
items(items.size, key = { it }, contentType = { 0 }) { index ->
    Box(
        Modifier.height(itemHeightDp).graphicsLayer {
            // Tính khoảng cách item so với center viewport
            val info = listState.layoutInfo
            val viewportCenter = info.viewportStartOffset + info.viewportSize.height / 2f
            val itemCenter = info.visibleItemsInfo
                .firstOrNull { it.index == index + halfVisible }
                ?.let { it.offset + it.size / 2f } ?: viewportCenter

            val distance = (abs(itemCenter - viewportCenter) / itemHeightPx).coerceIn(0f, 2f)
            val eased = (distance / 2f).let { it * it }  // quadratic easing

            // Tất cả visual effects — zero recomposition
            scaleX = lerp(1f, 0.3f, eased)
            scaleY = scaleX
            alpha = scaleX
            rotationX = ((itemCenter - viewportCenter) / itemHeightPx).coerceIn(-2f, 2f) * -18f
            translationY = ((itemCenter - viewportCenter) / itemHeightPx).coerceIn(-2f, 2f) * 2f
        }
    ) { Text(items[index], style = baseTextStyle) }
}
```

**Kết quả:** 0 recompositions per scroll frame. Scale, alpha, rotation, translation — tất cả tính từ scroll offset trong draw phase.

### So sánh

| | Before | After |
|---|--------|-------|
| Recompositions/frame | ~25+ | 0 |
| Animation states/item | 3 Animatable | 0 |
| Phase chạy effects | Composition | Draw |
| Offscreen buffer | Yes | No |

---

## Kỹ thuật bổ trợ

### 1. Callback chỉ khi scroll dừng

```kotlin
// TRƯỚC: fire mỗi frame
snapshotFlow { listState.firstVisibleItemIndex }.collectLatest { centerIndex = it }

// SAU: fire 1 lần khi settle
snapshotFlow { listState.isScrollInProgress }
    .distinctUntilChanged()
    .collectLatest { if (!it) onSelectedChanged(listState.firstVisibleItemIndex) }
```

### 2. Gradient overlay thay offscreen compositing

```kotlin
// TRƯỚC: tốn buffer allocation + blend mode
.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
.drawWithContent { drawRect(blendMode = BlendMode.DstIn) }

// SAU: gradient vẽ on-top, không cần buffer
Box(Modifier.matchParentSize().drawWithContent {
    drawContent()
    drawRect(Brush.verticalGradient(listOf(White, Transparent), endY = fadeRatio))
    drawRect(Brush.verticalGradient(listOf(Transparent, White),
        startY = size.height - fadeRatio, endY = size.height))
})
```

### 3. LazyColumn recycling hints

```kotlin
items(count, key = { it }, contentType = { 0 })
```

`contentType` giúp LazyColumn reuse composition slots hiệu quả hơn khi tất cả items cùng type.

---

## Khi nào dùng graphicsLayer vs animateXAsState?

| Dùng `graphicsLayer` | Dùng `animateXAsState` |
|----------------------|----------------------|
| Scroll-driven effects (LazyColumn, Pager) | One-shot transitions (click, toggle) |
| Nhiều items cùng animate mỗi frame | Ít items, ít tần suất |
| Chỉ cần transform (scale, alpha, rotation) | Cần thay đổi content (fontSize, color, text) |
| Performance-critical paths | Prototype / low-item-count UI |

`graphicsLayer` chỉ hỗ trợ transform properties — không thay đổi được text size hay color thực tế. Nhưng với scroll animations, scale + alpha thường tạo visual effect tương đương mà zero cost.

---

## Tóm lại

1. **`graphicsLayer` chạy ở Draw phase** — skip Composition + Layout hoàn toàn
2. **Tính visual effects từ scroll offset** trong lambda, không qua State
3. **3D effects miễn phí** — `rotationX`, `translationY` cùng phase, thêm không tốn gì
4. **Kết hợp gradient overlay** để tránh offscreen compositing overhead
5. **Callback settle-only** — không fire state change mỗi scroll frame

---

*Code trong bài là production code từ một Android quiz app, đã test trên mid-range devices.*
