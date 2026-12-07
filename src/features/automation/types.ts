export type AutomationType = "REMINDER" | "WEATHER";

export interface AutomationItem {
  id: string;
  startAt?: number;
  type: AutomationType;
  category?: "tablets" | "auto" | "hydration";
  title: string;
  subtitle?: string;
  mealTiming?: string;
  city: string;
  hour: number;
  minute: number;
  days?: number[];
  language: string;
  enabled: boolean;
}
