export default function Home() {
  return (
    <section className="panel">
      <p className="eyebrow">Web application</p>
      <h1>Care, connected.</h1>
      <p>
        TX Care UK connects verified professionals with clients. This app is the
        web client. Calls to <code>/api</code> are proxied to the Spring Boot
        service on port 8080.
      </p>
    </section>
  )
}
