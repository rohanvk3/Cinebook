import ManagedLogin from "./ManagedLogin";
import CodeForm from "./CodeForm";
import { usePathname } from "next/navigation";
import { authApi } from "@/services/auth";
import { useApp } from "@/providers/AppContext";

export default function SignInOptions() {
  const { open, modal, catalog, busy, run, identify } = useApp();
  const path = usePathname();
  if (["login", "staffCode"].includes(modal) && catalog?.identity?.url)
    return (
      <ManagedLogin
        url={catalog.identity.url}
        staffCode={modal === "staffCode"}
        {...{ open, busy, run, identify }}
      />
    );
  if (modal === "otp" || modal === "register")
    return (
      <CodeForm
        key={modal}
        registration={modal === "register"}
        {...{ open, busy, run, identify }}
      />
    );
  return (
    <>
      <h2>Sign in to CineBook</h2>
      {catalog?.otp && (
        <button className="primary w-full" onClick={() => open("otp")}>
          Sign in by email code
        </button>
      )}
      {catalog?.google && (
        <a
          className="btn w-full my-3"
          href={authApi.googleUrl}
          onClick={() =>
            sessionStorage.setItem("return", path + location.search)
          }
        >
          Continue with Google
        </a>
      )}
      {catalog?.otp ? (
        <button className="link mt-4" onClick={() => open("register")}>
          New here? Create an account
        </button>
      ) : (
        !catalog?.google && (
          <p>Email codes and Google sign-in are currently unavailable.</p>
        )
      )}
    </>
  );
}
