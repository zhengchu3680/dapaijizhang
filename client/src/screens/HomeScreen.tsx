import './HomeScreen.css';

interface HomeScreenProps {
  onCreateRoom: () => void;
  onNavigateHistory: () => void;
}

function HomeScreen({ onCreateRoom, onNavigateHistory }: HomeScreenProps) {
  return (
    <div className="screen home-screen">
      <header className="top-bar">
        <span className="app-title">APP name</span>
        <button className="profile-button" aria-label="个人中心">
          <span className="icon">👤</span>
        </button>
      </header>

      <section className="profile-card">
        <div className="avatar self">己</div>
        <div className="profile-info">
          <h2>自己的昵称</h2>
        </div>
      </section>

      <section className="stats-card">
        <button className="stat-button" type="button" onClick={onNavigateHistory}>
          <span className="highlight">赢 1 次</span>
        </button>
        <button className="stat-button" type="button" onClick={onNavigateHistory}>
          <span className="highlight lose">输 2 次</span>
        </button>
        <button className="stat-button" type="button" onClick={onNavigateHistory}>
          <span className="highlight rate">胜率 33.33%</span> 战绩
        </button>
      </section>

      <section className="actions">
        <button className="primary-button" type="button" onClick={onCreateRoom}>
          我要开房
        </button>
        <button className="secondary-button" type="button" disabled>
          扫码进房
        </button>
      </section>
    </div>
  );
}

export default HomeScreen;
