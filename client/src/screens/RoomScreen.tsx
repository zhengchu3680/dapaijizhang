import { LogEntry, RoomState } from '../types';
import './RoomScreen.css';

interface RoomScreenProps {
  room: RoomState;
  logs: LogEntry[];
  onBack: () => void;
  onOpenExpense: () => void;
}

const formatTime = (iso: string) => {
  const date = new Date(iso);
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
  });
};

const formatLatestAmount = (amount: number) => {
  if (amount <= 0) {
    return '(0)';
  }
  return `(+${amount})`;
};

function RoomScreen({ room, logs, onBack, onOpenExpense }: RoomScreenProps) {
  return (
    <div className="screen room-screen">
      <header className="top-bar">
        <button className="back-button" type="button" onClick={onBack}>
          ←
        </button>
        <span className="app-title">APP name</span>
        <span className="room-id">房间号：{room.id}</span>
      </header>

      <section className="notice">文字描述一行的高度，fontsize=20，文字颜色橙色</section>

      <section className="participants">
        <div className="scroll-container">
          {room.participants.map((participant) => (
            <div className="participant-card" key={participant.id}>
              <div
                className="avatar"
                style={{ backgroundColor: participant.avatarColor }}
              >
                {participant.name.slice(0, 1)}
              </div>
              <div className="participant-name">{participant.name}</div>
              <div className="participant-score">{participant.score}</div>
            </div>
          ))}
          {room.publicTargets.map((target) => (
            <div className="participant-card public" key={target.id}>
              <div className="avatar public-avatar">{target.label}</div>
              <div className="participant-name">{target.label}</div>
              <div className="participant-score">{formatLatestAmount(target.latestAmount)}</div>
              <div className="participant-subtext">总计 {target.total}</div>
            </div>
          ))}
          <button className="add-button" type="button" disabled>
            添加好友
          </button>
        </div>
      </section>

      <section className="log-area">
        <div className="log-list">
          {logs.map((log) => (
            <div className={`log-item ${log.type}`} key={log.id}>
              <div className="log-time">{formatTime(log.timestamp)}</div>
              <div className="log-message">{log.message}</div>
            </div>
          ))}
        </div>
      </section>

      <footer className="room-footer">
        <button className="footer-button" type="button" onClick={onOpenExpense}>
          支出
        </button>
        <button className="footer-button secondary" type="button" disabled>
          结算
        </button>
      </footer>
    </div>
  );
}

export default RoomScreen;
