import { useMemo, useState } from 'react';
import HomeScreen from './screens/HomeScreen';
import RoomScreen from './screens/RoomScreen';
import ExpenseScreen from './screens/ExpenseScreen';
import { LogEntry, Participant, PublicTarget, RoomState, View } from './types';

const generateId = () =>
  typeof crypto !== 'undefined' && 'randomUUID' in crypto
    ? crypto.randomUUID()
    : `log-${Math.random().toString(16).slice(2)}`;

const createParticipant = (id: string, name: string, avatarColor: string, score: number): Participant => ({
  id,
  name,
  avatarColor,
  score,
});

const createLog = (type: LogEntry['type'], message: string): LogEntry => ({
  id: generateId(),
  type,
  message,
  timestamp: new Date().toISOString(),
});

const formatJoinMessage = (name: string) => `${name} 进入了房间`;

const basePublicTargets: PublicTarget[] = [
  { id: 'tea', label: '茶', latestAmount: 0, total: 0 },
  { id: 'rice', label: '饭', latestAmount: 0, total: 0 },
];

const selfParticipantId = 'self';

const baseParticipants: Participant[] = [
  createParticipant(selfParticipantId, '自己的昵称', '#f39c12', 120),
  createParticipant('user-1', '微信用户879', '#4caf50', 90),
  createParticipant('user-2', '微信用户308', '#3498db', 60),
  createParticipant('user-3', 'chuu', '#9b59b6', 30),
];

const buildInitialRoomState = (): RoomState => {
  const participants = baseParticipants.map((participant) => ({ ...participant }));
  const publicTargets = basePublicTargets.map((target) => ({ ...target }));

  return {
    id: String(Math.floor(Math.random() * 1_0000_0000)).padStart(8, '0'),
    participants,
    publicTargets,
    logs: participants.map((participant) => createLog('join', formatJoinMessage(participant.name))),
  };
};

function App() {
  const [view, setView] = useState<View>('home');
  const [roomState, setRoomState] = useState<RoomState | null>(null);

  const sortedLogs = useMemo(
    () =>
      roomState?.logs
        .slice()
        .sort((a, b) => new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime()) ?? [],
    [roomState?.logs]
  );

  const handleCreateRoom = () => {
    setRoomState(buildInitialRoomState());
    setView('room');
  };

  const handleNavigateHome = () => {
    setView('home');
  };

  const handleNavigateExpense = () => {
    setView('expense');
  };

  const handleExpenseConfirm = (
    participantAdjustments: Record<string, number>,
    publicAdjustments: Record<'tea' | 'rice', number>
  ) => {
    if (!roomState) {
      return;
    }

    setRoomState((current) => {
      if (!current) {
        return current;
      }

      const logs: LogEntry[] = [];
      const giverName = current.participants.find((participant) => participant.id === selfParticipantId)?.name ?? '我';

      const updatedParticipants = current.participants.map((participant) => {
        const delta = participantAdjustments[participant.id] ?? 0;

        if (participant.id === selfParticipantId) {
          const totalOutgoing = Object.entries(participantAdjustments)
            .filter(([key]) => key !== selfParticipantId)
            .reduce((sum, [, value]) => sum + value, 0);
          const totalPublic = Object.values(publicAdjustments).reduce((sum, value) => sum + value, 0);
          const selfAdjustment = participantAdjustments[selfParticipantId] ?? 0;

          return {
            ...participant,
            score: participant.score - totalOutgoing - totalPublic - selfAdjustment,
          };
        }

        if (delta > 0) {
          logs.push(createLog('score', `${giverName} 记分给 ${participant.name} ${delta}`));
          return {
            ...participant,
            score: participant.score + delta,
          };
        }

        return participant;
      });

      const updatedPublicTargets = current.publicTargets.map((target) => {
        const amount = publicAdjustments[target.id as 'tea' | 'rice'] ?? 0;
        if (amount > 0) {
          logs.push(createLog('score', `${giverName} 记分给 ${target.label} ${amount}`));
          return {
            ...target,
            latestAmount: amount,
            total: target.total + amount,
          };
        }

        return target;
      });

      return {
        ...current,
        participants: updatedParticipants,
        publicTargets: updatedPublicTargets,
        logs: [...current.logs, ...logs],
      };
    });

    setView('room');
  };

  return (
    <div className="app-shell">
      {view === 'home' && (
        <HomeScreen
          onCreateRoom={handleCreateRoom}
          onNavigateHistory={() => {}}
        />
      )}
      {view === 'room' && roomState && (
        <RoomScreen
          room={roomState}
          logs={sortedLogs}
          onBack={handleNavigateHome}
          onOpenExpense={handleNavigateExpense}
        />
      )}
      {view === 'expense' && roomState && (
        <ExpenseScreen
          room={roomState}
          selfId={selfParticipantId}
          onCancel={() => setView('room')}
          onConfirm={handleExpenseConfirm}
        />
      )}
    </div>
  );
}

export default App;
