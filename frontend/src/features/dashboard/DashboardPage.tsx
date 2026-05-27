import { Area, AreaChart, ResponsiveContainer, Tooltip, XAxis } from "recharts";

const trend = [
  { month: "Jan", headcount: 122 },
  { month: "Feb", headcount: 128 },
  { month: "Mar", headcount: 132 },
  { month: "Apr", headcount: 136 },
  { month: "May", headcount: 141 }
];

export function DashboardPage() {
  return (
    <div className="grid gap-6">
      <header>
        <h1 className="text-2xl font-semibold">Workforce Dashboard</h1>
        <p className="text-sm text-foreground/70">Headcount, attendance, leave, and payroll signals.</p>
      </header>
      <section className="grid gap-4 md:grid-cols-4">
        {[
          ["Headcount", "141"],
          ["Attendance rate", "96.4%"],
          ["Pending leaves", "18"],
          ["Payroll month", "May"]
        ].map(([label, value]) => (
          <article key={label} className="rounded-lg border border-border bg-card p-4">
            <p className="text-sm text-foreground/65">{label}</p>
            <p className="mt-2 text-2xl font-semibold">{value}</p>
          </article>
        ))}
      </section>
      <section className="rounded-lg border border-border bg-card p-4">
        <h2 className="mb-4 text-base font-semibold">Headcount Trend</h2>
        <div className="h-72">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={trend}>
              <XAxis dataKey="month" />
              <Tooltip />
              <Area type="monotone" dataKey="headcount" stroke="hsl(var(--primary))" fill="hsl(var(--primary))" fillOpacity={0.18} />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </section>
    </div>
  );
}
