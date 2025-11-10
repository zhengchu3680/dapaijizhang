import { ChangeEvent, useMemo, useState } from 'react';
import { RoomState } from '../types';
import './ExpenseScreen.css';

interface ExpenseScreenProps {
  room: RoomState;
  selfId: string;
  onCancel: () => void;
  onConfirm: (
    participantAdjustments: Record<string, number>,
    publicAdjustments: Record<'tea' | 'rice', number>
  ) => void;
}

type ParticipantInputs = Record<string, number>;

type PublicInputs = Record<'tea' | 'rice', number>;

const emptyPublicInputs: PublicInputs = { tea: 0, rice: 0 };

function ExpenseScreen({ room, selfId, onCancel, onConfirm }: ExpenseScreenProps) {
  const [participantInputs, setParticipantInputs] = useState<ParticipantInputs>({});
  const [publicInputs, setPublicInputs] = useState<PublicInputs>(emptyPublicInputs);

  const selfParticipant = useMemo(
    () => room.participants.find((participant) => participant.id === selfId),
    [room.participants, selfId]
  );

  if (!selfParticipant) {
    return null;
  }

  const handleParticipantChange = (participantId: string, value: number) => {
    setParticipantInputs((prev) => ({
      ...prev,
      [participantId]: value,
    }));
  };

  const handlePublicChange = (targetId: 'tea' | 'rice', value: number) => {
    setPublicInputs((prev) => ({
      ...prev,
      [targetId]: value,
    }));
  };

  const sanitizeValue = (value: number) => {
    if (Number.isNaN(value)) {
      return 0;
    }
    return Math.max(0, Math.round(value));
  };

  const handleSubmit = () => {
    const sanitizedParticipants = Object.fromEntries(
      Object.entries(participantInputs)
        .map(([key, value]) => [key, sanitizeValue(value)])
        .filter(([, value]) => value > 0)
    );

    const sanitizedPublic = Object.fromEntries(
      (Object.entries(publicInputs) as [keyof PublicInputs, number][]).map(([key, value]) => [
        key,
        sanitizeValue(value),
      ])
    ) as PublicInputs;

    onConfirm(sanitizedParticipants, sanitizedPublic);
    setParticipantInputs({});
    setPublicInputs(emptyPublicInputs);
  };

  const otherParticipants = room.participants.filter((participant) => participant.id !== selfId);

  const handleNumberInput = (handler: (value: number) => void) =>
    (event: ChangeEvent<HTMLInputElement>) => {
      const value = Number(event.target.value.replace(/[^0-9]/g, ''));
      handler(Number.isNaN(value) ? 0 : value);
    };

  const resolveInputValue = (value: number | undefined) =>
    value && value > 0 ? String(value) : '';

  return (
    <div className="screen expense-screen">
      <header className="top-bar">
        <button className="back-button" type="button" onClick={onCancel}>
          ←
        </button>
        <span className="app-title">APP name</span>
        <span className="spacer" />
      </header>

      <section className="prompt">
        文本提示区域：18号字体，文字颜色。预留2行的高度。
      </section>

      <section className="self-section">
        <h3>填写您需要支出的分数：</h3>
        <div className="entry">
          <div className="avatar" style={{ backgroundColor: '#f39c12' }}>
            {selfParticipant.name.slice(0, 1)}
          </div>
          <div className="info">
            <div className="name">{selfParticipant.name}</div>
            <div className="score">当前分数：{selfParticipant.score}</div>
          </div>
          <input
            type="text"
            inputMode="numeric"
            pattern="[0-9]*"
            placeholder="0"
            value={resolveInputValue(participantInputs[selfId])}
            onChange={handleNumberInput((value) => handleParticipantChange(selfId, value))}
          />
        </div>
      </section>

      <section className="others-section">
        <h3>填写你需要支出的分数：</h3>
        <div className="entry-list">
          {otherParticipants.map((participant) => (
            <div className="entry" key={participant.id}>
              <div className="avatar" style={{ backgroundColor: participant.avatarColor }}>
                {participant.name.slice(0, 1)}
              </div>
              <div className="info">
                <div className="name">{participant.name}</div>
                <div className="score">当前分数：{participant.score}</div>
              </div>
              <input
                type="text"
                inputMode="numeric"
                pattern="[0-9]*"
                placeholder="0"
                value={resolveInputValue(participantInputs[participant.id])}
                onChange={handleNumberInput((value) => handleParticipantChange(participant.id, value))}
              />
            </div>
          ))}
        </div>
      </section>

      <section className="public-section">
        <h3>填写你需要支出的茶/饭：</h3>
        <div className="entry-list">
          {room.publicTargets.map((target) => (
            <div className="entry" key={target.id}>
              <div className="avatar public">{target.label}</div>
              <div className="info">
                <div className="name">{target.label}</div>
                <div className="score">累计：{target.total}</div>
              </div>
              <input
                type="text"
                inputMode="numeric"
                pattern="[0-9]*"
                placeholder="0"
                value={resolveInputValue(publicInputs[target.id])}
                onChange={handleNumberInput((value) => handlePublicChange(target.id, value))}
              />
            </div>
          ))}
        </div>
      </section>

      <footer className="expense-footer">
        <button className="submit-button" type="button" onClick={handleSubmit}>
          支出
        </button>
      </footer>
    </div>
  );
}

export default ExpenseScreen;
