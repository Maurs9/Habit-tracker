# "Today" home screen widget

**Why:** checking off is the most frequent action, and every existing widget is built
around one habit at a time.

**Goals:** a resizable list of active habits with today's state; check yes/no habits
without opening the app; numerical habits open value entry; "done/total" in the header.

**Non-goals:** day-progress ring, weekly grid, "+1" quick add.

**Approaches:** a scrolling RemoteViews list (chosen: shows any number of habits) or a
fixed number of rows (simpler, but cuts off habits that do not fit).

**Behaviour**
- Unfinished habits first; habits the app already counts as completed today stay
  visible at the bottom, checked.
- Tapping a yes/no row toggles it; a numerical row opens value entry; tapping the title
  opens the app.
- Settings: one section or all, hide completed, and the existing appearance options.
- Default size 3x3.
