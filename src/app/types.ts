import type { AutomationItem } from "../features/automation/types";
import type { ReminderItem } from "../features/reminders/types";

export type ActiveScreen =
  | { kind: "home" }
  | { kind: "reminders-calendar" }
  | { kind: "reminders" }
  | { kind: "detail"; item: ReminderItem; index: number }
  | { kind: "editor"; item: ReminderItem | null }
  | { kind: "automation" }
  | { kind: "weather-report" }
  | { kind: "add-weather"; item?: AutomationItem | null }
  | { kind: "automation-editor"; presetKind: "tablets" | "auto" | "hydration" }
  | {
      kind: "automation-item-editor";
      presetKind: "tablets" | "auto" | "hydration";
      item: AutomationItem | null;
    }
  | { kind: "todo" }
  | { kind: "todo-editor" }
  | { kind: "todo-calendar" }
  | { kind: "todo-progress" };
