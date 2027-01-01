
const rooms = [
  {
    id: 1,
    name: 'Beginner Table',
    description: 'Perfect for learning and playing.',
    boot: '₹10',
    players: '2 / 6',
    status: 'Waiting',
    icon: '♠',
  },
  {
    id: 2,
    name: 'Classic Table',
    description: 'Experience classic Teen Patti.',
    boot: '₹50',
    players: '4 / 6',
    status: 'Waiting',
    icon: '♥',
  },
  {
    id: 3,
    name: 'High Stakes',
    description: 'For experienced card players.',
    boot: '₹100',
    players: '3 / 6',
    status: 'Waiting',
    icon: '♦',
  },
]

function App() {
  return (
    <div className="min-h-screen bg-[#080d0b] text-white">
      {/* Navigation */}
      <header className="sticky top-0 z-50 border-b border-white/10 bg-[#080d0b]/95 backdrop-blur-xl">
        <nav className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 lg:px-8">
          <a href="#" className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-500/15 text-2xl text-emerald-400">
              ♠
            </div>
            <div>
              <h1 className="text-lg font-bold tracking-wide">
                TEEN<span className="text-emerald-400">PATTI</span>
              </h1>
              <p className="text-[10px] tracking-[0.25em] text-gray-500">
                MULTIPLAYER ARENA
              </p>
            </div>
          </a>

          <div className="hidden items-center gap-8 text-sm text-gray-400 md:flex">
            <a href="#home" className="transition hover:text-emerald-400">
              Home
            </a>
            <a href="#rooms" className="transition hover:text-emerald-400">
              Game Rooms
            </a>
            <a href="#features" className="transition hover:text-emerald-400">
              Features
            </a>
          </div>

          <div className="flex items-center gap-3">
            <a
              href="#wallet"
              className="rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-sm text-emerald-300 transition hover:bg-white/10"
            >
              ₹ 1,000
            </a>
            <a
              href="#rooms"
              className="hidden rounded-lg bg-emerald-500 px-4 py-2 text-sm font-semibold text-black transition hover:bg-emerald-400 sm:block"
            >
              Play Now
            </a>
          </div>
        </nav>
      </header>

      <main className="mx-auto max-w-7xl px-5 py-10 lg:px-8">
        {/* Hero */}
        <section
          id="home"
          className="relative overflow-hidden rounded-3xl border border-emerald-500/20 bg-gradient-to-br from-[#103c2b] via-[#0b241b] to-[#101a16] px-7 py-14 md:px-14 md:py-20"
        >
          <div className="absolute -right-20 -top-28 h-96 w-96 rounded-full bg-emerald-500/10 blur-3xl" />

          <div className="relative z-10 max-w-2xl">
            <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-emerald-400/20 bg-emerald-400/10 px-4 py-2 text-xs font-medium tracking-wider text-emerald-300">
              <span className="h-2 w-2 rounded-full bg-emerald-400" />
              YOUR TABLE. YOUR GAME.
            </div>

            <h2 className="text-4xl font-bold leading-tight tracking-tight md:text-6xl">
              The ultimate
              <span className="block text-emerald-400">
                Teen Patti
              </span>
              experience.
            </h2>

            <p className="mt-6 max-w-lg text-base leading-7 text-gray-300 md:text-lg">
              Join your friends, create private tables and experience
              multiplayer Teen Patti in a whole new way.
            </p>

            <div className="mt-9 flex flex-wrap gap-4">
              <a
                href="#rooms"
                className="rounded-xl bg-emerald-400 px-7 py-3.5 font-bold text-[#06130d] shadow-lg shadow-emerald-950/30 transition hover:-translate-y-0.5 hover:bg-emerald-300"
              >
                Explore Tables →
              </a>

              <a
                href="#features"
                className="rounded-xl border border-white/20 bg-white/5 px-7 py-3.5 font-semibold transition hover:bg-white/10"
              >
                Discover More
              </a>
            </div>
          </div>

          <div className="absolute bottom-7 right-10 hidden select-none items-center gap-3 text-7xl opacity-20 lg:flex">
            <span>♠</span>
            <span className="text-emerald-300">♥</span>
            <span>♣</span>
            <span className="text-red-400">♦</span>
          </div>
        </section>

        {/* Stats */}
        <section className="mt-8 grid grid-cols-1 gap-4 sm:grid-cols-3">
          <StatCard label="Available Tables" value="12" icon="♣" />
          <StatCard label="Players Online" value="248" icon="♟" />
          <StatCard label="Your Wallet" value="₹1,000" icon="◈" />
        </section>

        {/* Rooms */}
        <section id="rooms" className="scroll-mt-24 py-16">
          <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
            <div>
              <p className="mb-2 text-xs font-bold tracking-[0.25em] text-emerald-400">
                FIND YOUR TABLE
              </p>
              <h2 className="text-3xl font-bold">Game Rooms</h2>
              <p className="mt-2 text-sm text-gray-400">
                Choose a table and get ready to play.
              </p>
            </div>

            <span className="rounded-full border border-emerald-500/20 bg-emerald-500/10 px-4 py-2 text-xs text-emerald-300">
              ● Rooms preview
            </span>
          </div>

          <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
            {rooms.map((room) => (
              <article
                key={room.id}
                className="group rounded-2xl border border-white/10 bg-[#101915] p-6 transition duration-300 hover:-translate-y-1 hover:border-emerald-500/40 hover:bg-[#12221a]"
              >
                <div className="flex items-center justify-between">
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-emerald-500/10 text-2xl text-emerald-400">
                    {room.icon}
                  </div>

                  <span className="rounded-full bg-emerald-500/10 px-3 py-1 text-xs text-emerald-300">
                    {room.status}
                  </span>
                </div>

                <h3 className="mt-6 text-xl font-bold">{room.name}</h3>
                <p className="mt-2 text-sm text-gray-400">
                  {room.description}
                </p>

                <div className="my-6 grid grid-cols-2 gap-4 border-y border-white/10 py-4">
                  <div>
                    <p className="text-xs text-gray-500">Boot Amount</p>
                    <p className="mt-1 font-semibold text-emerald-300">
                      {room.boot}
                    </p>
                  </div>

                  <div>
                    <p className="text-xs text-gray-500">Players</p>
                    <p className="mt-1 font-semibold">{room.players}</p>
                  </div>
                </div>

                <button
                  type="button"
                  disabled
                  className="w-full cursor-not-allowed rounded-xl border border-white/10 bg-white/5 py-3 text-sm font-semibold text-gray-500"
                  title="Room joining will be connected to the backend in a later step"
                >
                  Coming Soon
                </button>
              </article>
            ))}
          </div>
        </section>

        {/* Features */}
        <section
          id="features"
          className="scroll-mt-24 rounded-3xl border border-white/10 bg-[#101915] p-8 md:p-12"
        >
          <p className="text-xs font-bold tracking-[0.25em] text-emerald-400">
            BUILT FOR MULTIPLAYER
          </p>
          <h2 className="mt-3 text-3xl font-bold">
            More than just a card game.
          </h2>

          <div className="mt-9 grid gap-8 md:grid-cols-3">
            <Feature
              icon="⚡"
              title="Real-time Gameplay"
              description="A responsive multiplayer experience powered by real-time communication."
            />
            <Feature
              icon="🔒"
              title="Secure Accounts"
              description="JWT-based authentication and protected player accounts."
            />
            <Feature
              icon="♠"
              title="Private Tables"
              description="Create rooms, invite friends and manage your own table."
            />
          </div>
        </section>

        {/* Footer */}
        <footer className="mt-16 flex flex-col justify-between gap-4 border-t border-white/10 py-8 text-sm text-gray-500 sm:flex-row">
          <p>© 2027 Teen Patti Multiplayer. Built with React & Spring Boot.</p>
          <p className="text-emerald-400">Play smart. Play together.</p>
        </footer>
      </main>
    </div>
  )
}

function StatCard({ label, value, icon }) {
  return (
    <div className="rounded-2xl border border-white/10 bg-[#101915] p-6">
      <div className="flex items-center justify-between">
        <p className="text-sm text-gray-400">{label}</p>
        <span className="text-xl text-emerald-400">{icon}</span>
      </div>
      <p className="mt-3 text-3xl font-bold tracking-tight">{value}</p>
    </div>
  )
}

function Feature({ icon, title, description }) {
  return (
    <div>
      <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-xl bg-emerald-500/10 text-2xl">
        {icon}
      </div>
      <h3 className="text-lg font-semibold">{title}</h3>
      <p className="mt-2 text-sm leading-6 text-gray-400">{description}</p>
    </div>
  )
}

export default App
