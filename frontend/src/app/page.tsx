export default function Home() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center p-6 text-center">
      <div className="max-w-xl space-y-4">
        <span className="inline-block rounded-full border border-zinc-800 bg-zinc-900 px-3 py-1 text-xs font-medium text-zinc-300">
          Frontend Base
        </span>
        <h1 className="text-4xl font-bold tracking-tight text-white sm:text-5xl">
          CineReserve
        </h1>
        <p className="text-base text-zinc-400">
          Plataforma de reserva de ingressos e gerenciamento de sessões de cinema.
        </p>
      </div>
    </main>
  );
}
