import ApiStatus from '../components/ApiStatus'

export default function LandingPage() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-8 bg-slate-950 px-6 text-center text-slate-100">
      <div className="space-y-3">
        <h1 className="text-4xl font-bold tracking-tight sm:text-5xl">Event Ticketing</h1>
        <p className="text-lg text-slate-400">Pick your seat live. No double bookings.</p>
      </div>
      <ApiStatus />
    </main>
  )
}
