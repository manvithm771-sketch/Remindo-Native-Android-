export interface TodoItem {
  id: string;
  title: string;
  completed: boolean;
  missed?: boolean;
  createdAt: number;
  dueAt?: number;
}
