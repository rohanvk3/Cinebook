import "@fontsource-variable/manrope";
import "@fontsource/barlow-condensed/800.css";
import "@/styles";
import AppProvider from "@/providers/AppProvider";
import AppShell from "@/components/layout/AppShell";
export const metadata = {
  icons: { icon: "/cinebook.png", apple: "/cinebook.png" },
  title: "CineBook · Movie tickets",
  description: "Find movies, explore local cinemas and reserve your seats.",
};
export default function Layout({ children }) {
  return (
    <html lang="en" suppressHydrationWarning>
      <head>
        <script
          dangerouslySetInnerHTML={{
            __html: `
              const root = document.documentElement;
              if (new URLSearchParams(location.search).has('cine_login') || location.hash.startsWith('#session=')) {
                root.dataset.signingIn = 'true';
              }
              try { root.dataset.theme = localStorage.getItem('cine-theme') === 'light' ? 'light' : 'dark' } catch {}
            `,
          }}
        />
      </head>
      <body>
        <AppProvider>
          <AppShell>{children}</AppShell>
        </AppProvider>
      </body>
    </html>
  );
}
