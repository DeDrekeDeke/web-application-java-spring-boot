import { useEffect, useState, useRef } from "react";
import {
  Box,
  ToggleButton,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  useMediaQuery,
  Card,
  CardContent,
  Typography,
  Button,
  Dialog,
  DialogContent,
  CircularProgress,
} from "@mui/material";
import {
  Groups,
  AttachMoney,
  AccessTime,
  Percent,
  ArrowDropUp,
  ArrowDropDown,
} from "@mui/icons-material";
import { useTheme } from "@mui/material/styles";
import Bet from "./components/Bet";
import { useAuth } from "../../contexts/authProvider";
import { useSearchParams } from "react-router-dom";

export default function Bets() {
  const { user, token, isAuthenticated } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const [bets, setBets] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);

  const prevSearchParams = useRef(searchParams.toString());
  const loaderRef = useRef(null);



  useEffect(() => {
    const currentParams = searchParams.toString();
    if (currentParams !== prevSearchParams.current) {
      setPage(0);
      setHasMore(true);
      prevSearchParams.current = currentParams;
    }
  }, [searchParams]);

  useEffect(() => {
    const controller = new AbortController();
    const signal = controller.signal;

    const fetchBets = async () => {
      setLoading(true);

      try {
        const params = new URLSearchParams(searchParams.toString());
        params.set("page", page);
        params.set("pageSize", 20);

        const headers = user !== null ? { Authorization: `Bearer ${token}` } : {};

        const response = await fetch("/api/topics?" + params.toString(), {
          headers,
          signal,
        });

        if (!response.ok) throw new Error("Network response was not ok");

        const data = await response.json();

        if (!signal.aborted) {
          setBets((prev) => {
            if (page === 0) return data.content;

            const existingIds = new Set(prev.map((b) => b.id));
            const uniqueNewBets = data.content.filter((b) => !existingIds.has(b.id));
            return [...prev, ...uniqueNewBets];
          });

          setHasMore(!data.last);
        }
      } catch (error) {
        if (error.name !== "AbortError") {
          console.error("Failed to fetch bets:", error);
        }
      } finally {
        if (!signal.aborted) setLoading(false);
      }
    };

    fetchBets();

    return () => controller.abort();
  }, [page, searchParams, user, token]);

  useEffect(() => {
    const currentLoader = loaderRef.current;
    if (!currentLoader || loading) return;

    const observer = new IntersectionObserver(
      (entries) => {
        const first = entries[0];
        if (first.isIntersecting && hasMore) {
          setPage((prevPage) => prevPage + 1);
        }
      },
      { threshold: 0.5, rootMargin: "100px" }
    );

    observer.observe(currentLoader);

    return () => {
      if (currentLoader) observer.unobserve(currentLoader);
    };
  }, [loading, hasMore]);


  const [openBetId, setOpenBetId] = useState(null);

  const toggleFilter = (key) => {
    setSearchParams((prev) => {
      const newParams = new URLSearchParams(prev);
      const currentVal = newParams.get(key);

      if (currentVal === "true") newParams.set(key, "false");
      else if (currentVal === "false") newParams.delete(key);
      else newParams.set(key, "true");

      return newParams;
    });
  };

  const handleSort = (key) => {
    setSearchParams((prev) => {
      const newParams = new URLSearchParams(prev);
      if (newParams.get("sort") === key) {
        if (newParams.get("descending") === "true") newParams.delete("descending");
        else newParams.set("descending", "true");
      } else {
        newParams.set("sort", key);
        newParams.delete("descending");
      }
      return newParams;
    });
  };

  const renderSortIcon = (key) => {
    if (searchParams.get("sort") !== key) return null;
    return searchParams.get("descending") === "true" ? (
      <ArrowDropDown fontSize="small" sx={{ verticalAlign: 'middle' }} />
    ) : (
      <ArrowDropUp fontSize="small" sx={{ verticalAlign: 'middle' }} />
    );
  };

  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down("sm"));

  const getFilterColor = (key) => {
     if (!searchParams.has(key)) return "rgba(255, 255, 255, 0.1)";
     return searchParams.get(key) === "true"
        ? "rgba(128, 255, 0, 0.66)"
        : "rgba(255, 0, 0, 0.66)";
  };

  return (
    <Box
      sx={{
        position: "relative",
        minHeight: "100vh",
        bgcolor: "rgba(12, 12, 12, 0.9)",
        color: "#fff",
        p: 3,
      }}
    >
      <Box sx={{ display: "flex", justifyContent: "center", gap: 1, mb: 3, flexWrap: "wrap" }}>
        {[...["ended"], ...(isAuthenticated ? ["participating", "created"] : [])].map((key) => (
          <ToggleButton
            key={key}
            value={key}
            selected={searchParams.has(key)}
            onChange={() => toggleFilter(key)}
            sx={{
              borderRadius: "50px",
              textTransform: "capitalize",
              px: 3,
              border: "none",
              fontWeight: "bold",
              color: "#fff",
              background: getFilterColor(key),
              "&:hover": {
                background: getFilterColor(key),
                filter: "brightness(1.2)",
              },
              "&.Mui-selected": {
                 background: getFilterColor(key),
                 color: "#fff"
              }
            }}
          >
            {key}
          </ToggleButton>
        ))}
      </Box>

      {isMobile ? (
        <Box sx={{ display: "flex", flexDirection: "column", gap: 2 }}>
          {bets.map((bet) => (
            <Card
              key={bet.id}
              sx={{ bgcolor: "#1a1a1a", border: "1px solid rgba(255,255,255,0.03)" }}
              onClick={() => setOpenBetId(bet.id)}
            >
              <CardContent sx={{ pb: 1 }}>
                <Typography variant="subtitle1" sx={{ color: "#f760e7", fontWeight: "bold", mb: 0.5 }}>
                  {bet.description}
                </Typography>
              </CardContent>
            </Card>
          ))}

          <Dialog
            open={openBetId !== null}
            onClose={() => setOpenBetId(null)}
            fullWidth
            maxWidth="sm"
            PaperProps={{ sx: { bgcolor: "#121212", color: "#fff" } }}
          >
            <DialogContent>
              {openBetId && <Bet bet={bets.find((b) => b.id === openBetId)} />}
              <Box sx={{ mt: 1, display: "flex", justifyContent: "flex-end" }}>
                <Button onClick={() => setOpenBetId(null)} sx={{ color: "#fff" }}>
                  Close
                </Button>
              </Box>
            </DialogContent>
          </Dialog>
        </Box>
      ) : (
        <TableContainer
          component={Paper}
          elevation={0}
          sx={{
            bgcolor: "rgba(30,30,30,0.9)",
            borderRadius: "16px",
          }}
        >
          <Table>
            <TableHead>
              <TableRow>
                <TableCell sx={{ color: "#f760e7", width: "25%" }}>
                  Bet {renderSortIcon("description")}
                </TableCell>
                {/* Simplified Headers for brevity */}
                {[
                  { id: "PARTICIPANTS", icon: <Groups fontSize="small" />, width: "10%" },
                  { id: "TOTAL_BET", icon: <AttachMoney fontSize="small" />, width: "10%" },
                  { id: "COEFFICIENT", icon: <Percent fontSize="small" />, width: "10%" },
                  { id: "CREATED", icon: <AccessTime fontSize="small" />, width: "10%" },
                  { id: "DEADLINE", icon: <AccessTime fontSize="small" />, width: "15%" },
                ].map((head) => (
                  <TableCell
                    key={head.id}
                    sx={{ color: "#f760e7", width: head.width, cursor: "pointer" }}
                    onClick={() => handleSort(head.id)}
                  >
                    <Box component="span" sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                      {head.icon} {renderSortIcon(head.id)}
                    </Box>
                  </TableCell>
                ))}
                <TableCell sx={{ color: "#f760e7", width: "10%" }}>Status</TableCell>
                <TableCell sx={{ color: "#f760e7", width: "20%" }}>Action</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {bets.map((bet) => (
                <Bet key={bet.id} bet={bet} />
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      <Box ref={loaderRef} sx={{ height: "50px", display: "flex", justifyContent: "center", p: 2 }}>
          {loading && <CircularProgress size={24} sx={{ color: "#f760e7" }} />}
      </Box>
    </Box>
  );
}