import { useState } from "react";
import {
  Box,
  Button,
  TextField,
  Typography,
  Paper,
  useMediaQuery,
  Card,
  CardContent,
  Alert,
} from "@mui/material";
import { useTheme } from "@mui/material/styles";
import { Add } from "@mui/icons-material";
import { useAuth } from "../../../contexts/authProvider";
import { useNavigate } from "react-router-dom";

export default function CreateBet() {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down("sm"));
  const { token } = useAuth();
  const navigate = useNavigate()

  const [description, setDescription] = useState("");
  const [betDeadline, setBetDeadline] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState(false);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async () => {
    setError("");
    setSuccess(false);

    if (!description.trim()) {
      setError("Please enter a bet description");
      return;
    }

    if (!betDeadline) {
      setError("Please select a deadline");
      return;
    }

    const deadlineDate = new Date(betDeadline);
    if (deadlineDate <= new Date()) {
      setError("Deadline must be in the future");
      return;
    }

    setLoading(true);


    try {
      const response = await fetch("/api/topics", {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${token}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          description: description.trim(),
          betDeadline: deadlineDate.toISOString(),
        }),
      });

      const data = await response.json();

      if (!response.ok) {
        setError(data["message"] || "Failed to create bet");
        setLoading(false);
        return;
      }

      navigate("/bets?sort=CREATED&created=true&descending=true")
      setSuccess(true);
      setDescription("");
      setBetDeadline("");
      setLoading(false);
    } catch (err) {
      setError("An error occurred. Please try again.");
      setLoading(false);
    }
  };

  const inputStyles = {
    "& .MuiOutlinedInput-root": {
      color: "#fff",
      "& fieldset": { borderColor: "rgba(247,96,231,0.5)" },
      "&:hover fieldset": { borderColor: "#f760e7" },
      "&.Mui-focused fieldset": { borderColor: "#f760e7" },
    },
    "& .MuiInputLabel-root": { color: "rgba(255,255,255,0.7)" },
    "& .MuiInputLabel-root.Mui-focused": { color: "#f760e7" },
  };

  const containerContent = (
    <Box>
      <Typography
        variant={isMobile ? "h5" : "h4"}
        sx={{
          color: "#f760e7",
          fontWeight: "bold",
          mb: 3,
          textAlign: "center",
        }}
      >
        Create New Topic
      </Typography>

      {error && (
        <Alert
          severity="error"
          sx={{
            mb: 2,
            bgcolor: "rgba(255,0,0,0.1)",
            color: "#fff",
            "& .MuiAlert-icon": { color: "#ff5252" }
          }}
        >
          {error}
        </Alert>
      )}

      {success && (
        <Alert
          severity="success"
          sx={{
            mb: 2,
            bgcolor: "rgba(55,255,0,0.1)",
            color: "#fff",
            "& .MuiAlert-icon": { color: "#37ff00" }
          }}
        >
          Bet created successfully! Redirecting...
        </Alert>
      )}

      <TextField
        fullWidth
        label="Topic Description"
        multiline
        rows={isMobile ? 3 : 4}
        value={description}
        onChange={(e) => setDescription(e.target.value)}
        sx={{ ...inputStyles, mb: 3, p: 0 }}
      />

      <Box sx={{ mb: 3, display: "flex", alignItems: "center", gap: 1 }}>
        <TextField
          fullWidth
          label="Deadline"
          type="datetime-local"
          value={betDeadline}
          onChange={(e) => setBetDeadline(e.target.value)}
          InputLabelProps={{ shrink: true }}
          sx={inputStyles}
        />
      </Box>

      <Button
        onClick={handleSubmit}
        disabled={loading}
        fullWidth
        variant="contained"
        startIcon={loading ? null : <Add />}
        sx={{
          backgroundColor: "#f760e7",
          borderRadius: "10px",
          py: 1.5,
          fontSize: isMobile ? "0.9rem" : "1rem",
          fontWeight: "bold",
          "&:hover": { backgroundColor: "#d44dc4" },
          "&:disabled": { backgroundColor: "#616161", color: "#9e9e9e" },
        }}
      >
        {loading ? "Creating..." : "Create Bet"}
      </Button>

      <Box sx={{ mt: 3, pt: 3, borderTop: "1px solid rgba(255,255,255,0.1)" }}>
        <Typography variant="body2" sx={{ color: "rgba(255,255,255,0.5)", textAlign: "center" }}>
          Make sure your bet description is clear and the deadline is realistic.
        </Typography>
      </Box>
    </Box>
  );

  return (
    <Box
      sx={{
        minHeight: "100vh",
        bgcolor: "rgba(12, 12, 12, 0.9)",
        color: "#fff",
        p: isMobile ? 2 : 3,
        display: "flex",
        justifyContent: "center",
        alignItems: "center",
      }}
    >
      {isMobile ? (
        <Card
          sx={{
            bgcolor: "#1a1a1a",
            border: "1px solid rgba(247,96,231,0.3)",
            borderRadius: "16px",
            width: "100%",
            maxWidth: "500px",
          }}
        >
          <CardContent sx={{ p: 3 }}>{containerContent}</CardContent>
        </Card>
      ) : (
        <Paper
          elevation={0}
          sx={{
            bgcolor: "rgba(30,30,30,0.9)",
            borderRadius: "16px",
            p: 4,
            width: "100%",
            maxWidth: "600px",
            border: "1px solid rgba(247,96,231,0.3)",
          }}
        >
          {containerContent}
        </Paper>
      )}
    </Box>
  );
}