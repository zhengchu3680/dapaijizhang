export type View = 'home' | 'room' | 'expense';

export interface Participant {
  id: string;
  name: string;
  avatarColor: string;
  score: number;
}

export interface PublicTarget {
  id: 'tea' | 'rice';
  label: string;
  latestAmount: number;
  total: number;
}

export interface LogEntry {
  id: string;
  type: 'join' | 'score';
  message: string;
  timestamp: string;
}

export interface RoomState {
  id: string;
  participants: Participant[];
  publicTargets: PublicTarget[];
  logs: LogEntry[];
}
