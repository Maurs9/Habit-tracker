# Sync destination

The app can keep one file up to date with a copy of your database, for example in Google Drive.
It has no network permission: it writes the file through Android's document picker, and the app that
holds the file uploads it.

## Set up

1. Open **Settings → Database → Sync destination**.
2. Pick the app and folder, then save `uhabits-latest.db`.
3. **Sync now** shows when the last copy was saved, or that the last attempt failed.

Tap **Sync destination** again to change the file or stop syncing. The copy is not encrypted and
contains all habits, history and notes.

After reinstalling the app, import your data **before** choosing the destination, so an empty database
is not written over your last copy.

## When the file is written

- When you leave the app, if the data changed.
- After a change made from a widget, a notification or automation while the app is closed.
- When you open the habit list, if the data changed or the last copy is more than a day old.
- When you tap **Sync now**, even if nothing changed.

The copy is one-way. Changes made to the file are overwritten and never read back; use
**Import data** to restore from it. If Android stops the app during a write, the next attempt
writes the file again.

## Reading the file with another program or an agent

The file is a SQLite database. Open it read-only.

| Table | Columns that matter |
| :--- | :--- |
| `Habits` | `id`, `name`, `question`, `description`, `type`, `freq_num`, `freq_den`, `target_type`, `target_value`, `unit`, `archived`, `tags`, `section_id` |
| `Repetitions` | `habit` (a `Habits.id`), `timestamp`, `value`, `notes` |
| `Sections` | `id`, `name`, `position` |

- `timestamp` is midnight UTC of the day, in milliseconds: `date(timestamp / 1000, 'unixepoch')`.
- `freq_num` / `freq_den` means "`freq_num` times every `freq_den` days".
- `Habits.type`: `0` is yes/no, `1` is measurable.
- For measurable habits, `target_type` is `0` for "at least" and `1` for "at most", `value` is the
  measured amount multiplied by 1000, and `target_value` is not multiplied.

| `value` | Meaning |
| :--- | :--- |
| `-3` | Skipped |
| `-1` | No answer (the row holds a note) |
| `0` | Yes/no habit: not done. Measurable habit: measured zero |
| `2` | Yes/no habit: done |

Only what was entered is stored. Automatic rest days, scores and streaks are computed by the app,
so a day without a row is not necessarily a missed day.

```sql
SELECT h.name, date(r.timestamp / 1000, 'unixepoch') AS day, r.value, r.notes
FROM Repetitions r JOIN Habits h ON h.id = r.habit
ORDER BY day DESC, h.position;
```
