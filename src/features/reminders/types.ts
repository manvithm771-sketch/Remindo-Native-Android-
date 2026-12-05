export type RepeatMode = "None" | "Daily" | "Weekly";

export interface ReminderItem {
  id: string;
  title: string;
  timeMillis: number;
  startAt?: number;
  language: string;
  repeat: RepeatMode;
  enabled: boolean;
  description: string;
  completedOccurrenceAt?: number;
  hiddenFromHome?: boolean;
}

export interface IncomingCallPayload {
  id: string;
  title: string;
  spokenMessage: string;
  occurrenceTimeMillis?: number;
}
