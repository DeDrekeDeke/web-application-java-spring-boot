import {
    Box,
    Button,
    TableCell,
    TableRow,
    Typography,
    Chip,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField,
    RadioGroup,
    FormControlLabel,
    Radio,
    Card,
    CardContent,
    useMediaQuery
} from "@mui/material";

import { useEffect, useState } from "react";
import { useTheme } from "@mui/material/styles";
import { useAuth } from "../../../contexts/authProvider";
import { useSock } from "../../../contexts/sockProvider";

const statusChip = (outcome, betDeadline) => {
    if(outcome == null) {
        if (((new Date()) - betDeadline) > 0) {
            return <Chip label="Pending" sx={{ bgcolor: "#ff9800", color: "#fff" }} />;
        }
        return <Chip label="Open" sx={{ bgcolor: "#37ff0060", color: "#fff" }} />;
    }

    return <Chip label={outcome ? "True" : "False"} sx={{ bgcolor: outcome ? "#37ff0060" : "#ff0000ff", color: "#fff" }} />
};

export default function Bet({ bet }) {
    const {user, isAuthenticated, token} = useAuth();
    const {subscribe} = useSock();

    let username = (user && user["username"]) || null


    const [state, setState] = useState(bet)
    let { id, authorUsername, description, participants, totalAmount, createdAt, betDeadline, outcome, coefficientTrue, coefficientFalse, stakes } = state;
  useEffect(() => {
    const unsubscribe = subscribe(`/topic/${id}/queue/messages`, (msg) => {

    setState(prev => {


        const updated = {...prev}

        for(const field in msg) {
            if(msg[field] !== null && field !== "stakes") {
                updated[field] = msg[field]
            }
        }
        return updated
        })
    });

    return () => {
      if (unsubscribe) unsubscribe();
    };
  }, [id, subscribe]);

    createdAt = new Date(createdAt)
    betDeadline = new Date(betDeadline)

    let stakedAmount = (stakes.reduce((total, bet) => total + bet.amount, 0) / 100).toFixed(2)

    const [actionDialogOpen, setActionDialogOpen] = useState(false);
    const [actionSelection, setActionSelection] = useState(null);
    const [dialogStake, setDialogStake] = useState(0);
    const [dialogPrediction, setDialogPrediction] = useState("true");
    const isCreator = authorUsername === username;

    const theme = useTheme();
    const isMobile = useMediaQuery(theme.breakpoints.down("sm"));

    const updateStake = () => {
        (async () => {
            const response = await fetch("/api/bets", {
                method: "POST",
                headers: {
                    "Authorization": `Bearer ${token}`,
                    "Content-Type": "application/json"

                },
                body: JSON.stringify({
                    topicId: id,
                    amount: dialogStake * 100,
                    outcome: dialogPrediction
                })
            })
            const data = await response.json()
            if (!response.ok) {
                alert(data["message"])
                return
            }

            setState(prev => ({...prev, stakes: [...prev.stakes, data]}))
            console.log(data)
            // window.location.reload()
        })()
    };

    const setResult = (outcome) => {
        (async () => {
            const response = await fetch(`/api/topics/${id}/`, {
                method: "PUT",
                headers: {
                    "Authorization": `Bearer ${token}`,
                    "Content-Type": "application/json"

                },
                body: JSON.stringify({
                    outcome
                })
            })
            if (!response.ok) {
                const data = await response.json()
                alert(data["message"])
                return
            }
            // window.location.reload()
        })()
    };


    const canPlaceBet = isAuthenticated && ((new Date()) - betDeadline) < 0
    const canSetOutcome = isCreator && outcome == null


    return <>
        {isMobile ?
                <Card sx={{ bgcolor: "#1a1a1a", color: "#fff", mb: 2, border: "1px solid rgba(247,96,231,0.3)" }}>
                    <CardContent>
                        <Typography variant="h6" sx={{ color: "#f760e7", fontWeight: "bold" }}>{description}</Typography>
                        <Typography variant="body2">Participants: {participants}</Typography>
                        <Typography variant="body2">Amount: ${(state.totalAmount / 100).toFixed(2)}</Typography>
                        <Typography variant="body2">Quotient: {coefficientTrue.toFixed(2)} / {coefficientFalse.toFixed(2)}</Typography>
                        <Typography variant="body2">Start: {createdAt.toLocaleDateString()}</Typography>
                        <Typography variant="body2">Deadline: {betDeadline.toLocaleDateString()}</Typography>

                        <Box sx={{ mt: 1 }}>{statusChip(outcome, betDeadline)}</Box>

                        <Button
                            fullWidth
                            variant="contained"
                            sx={{ backgroundColor: "#f760e7", borderRadius: "10px", mt: 2, '&:hover': { backgroundColor: '#d44dc4' } }}
                            onClick={() => setActionDialogOpen(true)}
                        >
                            Actions
                        </Button>
                    </CardContent>
                </Card>
            :

            <TableRow hover sx={{ '&:hover': { backgroundColor: 'rgba(247,96,231,0.05)' } }}>
                <TableCell sx={{ color: '#fff' }}>{description}</TableCell>
                <TableCell sx={{ color: '#fff' }}>{participants}</TableCell>
                <TableCell sx={{ color: '#fff' }}>${(totalAmount / 100).toFixed(2)}</TableCell>
                <TableCell sx={{ color: '#fff' }}>{coefficientTrue.toFixed(2)} / {coefficientFalse.toFixed(2)}</TableCell>
                <TableCell sx={{ color: '#fff' }}>{createdAt.toLocaleDateString()}</TableCell>
                <TableCell sx={{ color: '#fff' }}>{betDeadline.toLocaleDateString()}</TableCell>
                <TableCell>{statusChip(outcome, betDeadline)}</TableCell>

                <TableCell>
                    <Button variant="contained" sx={{color: (canSetOutcome || canPlaceBet) ? "#fff" : "#616161ff" , backgroundColor: (canSetOutcome || canPlaceBet) ? '#f760e7' : "#373737ff", borderRadius: '10px', '&:hover': { backgroundColor: (canSetOutcome || canPlaceBet) ? '#d44dc4' : "#373737ff" } }} onClick={() => setActionDialogOpen(true && (canSetOutcome || canPlaceBet))}>Actions</Button>
                </TableCell>
            </TableRow>
        }

            {stakes.length !== 0 && <TableRow>
                <TableCell colSpan={10} sx={{ bgcolor: '#1a1a1a' }}>
                    <Box sx={{ p: 2 }}>
                        <Typography variant="body2" sx={{ color: '#fff', fontWeight: 'bold', mb: 1 }}>Your Total: ${stakedAmount}</Typography>

                        {stakes.map((s, i) => (
                            <Typography key={i} sx={{ color: '#fff' }}>
                                {(new Date(s.createdAt)).toLocaleDateString()} - ${(s.amount / 100).toFixed(2)} — Prediction: {s.outcome ? "True" : "False"}
                            </Typography>
                        ))}

                    </Box>
                </TableCell>
            </TableRow>
            }
            <Dialog
                open={actionDialogOpen}
                onClose={() => setActionDialogOpen(false)}
                fullWidth
                maxWidth="sm"
                PaperProps={{
                    sx: {
                        bgcolor: '#1a1a1a',
                        color: '#fff',
                        borderRadius: '10px',
                        border: '1px solid rgba(247,96,231,0.3)'
                    }
                }}
            >
                <DialogTitle sx={{ color: '#f760e7', fontWeight: 'bold' }}>Actions for this bet</DialogTitle>
                <DialogContent sx={{ bgcolor: '#1a1a1a' }}>
                    <RadioGroup value={actionSelection} onChange={(e) => setActionSelection(e.target.value)}>
                        {canPlaceBet && <FormControlLabel value="stake" control={<Radio sx={{ color: '#f760e7', '&.Mui-checked': { color: '#f760e7' } }} />} label="Place bet" sx={{ color: '#fff' }} />}
                        {canSetOutcome && <FormControlLabel value="result" control={<Radio sx={{ color: '#f760e7', '&.Mui-checked': { color: '#f760e7' } }} />} label="Set outcome" sx={{ color: '#fff' }} />}
                    </RadioGroup>

                    {actionSelection === 'stake' && (
                        <Box sx={{ mt: 2, display: 'flex', gap: 1, alignItems:'center' }}>
                            <TextField
                                label="Amount"
                                type="number"
                                value={dialogStake !== 0 && dialogStake}
                                onChange={(e) => setDialogStake(Number(e.target.value))}
                                sx={{
                                    '& .MuiOutlinedInput-root': {
                                        color: '#fff',
                                        '& fieldset': { borderColor: 'rgba(247,96,231,0.5)' },
                                        '&:hover fieldset': { borderColor: '#f760e7' },
                                        '&.Mui-focused fieldset': { borderColor: '#f760e7' }
                                    },
                                    '& .MuiInputLabel-root': { color: 'rgba(255,255,255,0.7)' },
                                    '& .MuiInputLabel-root.Mui-focused': { color: '#f760e7' }
                                }}
                            />

                            <RadioGroup row value={dialogPrediction} onChange={(e) => setDialogPrediction(e.target.value)}>
                                <FormControlLabel value="true" control={<Radio sx={{ color: '#f760e7', '&.Mui-checked': { color: '#f760e7' } }} />} label="True" sx={{ color: '#fff' }} />
                                <FormControlLabel value="false" control={<Radio sx={{ color: '#f760e7', '&.Mui-checked': { color: '#f760e7' } }} />} label="False" sx={{ color: '#fff' }} />
                            </RadioGroup>
                        </Box>
                    )}
                </DialogContent>

                <DialogActions sx={{ bgcolor: '#1a1a1a', borderTop: '1px solid rgba(247,96,231,0.2)' }}>
                    <Button onClick={() => setActionDialogOpen(false)} sx={{ color: '#fff', '&:hover': { bgcolor: 'rgba(247,96,231,0.1)' } }}>Cancel</Button>
                    {actionSelection === 'stake' && (
                        <Button onClick={() => { updateStake(); setActionDialogOpen(false); }} variant="contained" sx={{ backgroundColor: "#f760e7", '&:hover': { backgroundColor: '#d44dc4' } }}>Confirm stake</Button>
                    )}
                    {actionSelection === 'result' && isCreator && (
                        <>
                            <Button onClick={() => { setResult(true); setActionDialogOpen(false); }} variant="contained" sx={{ backgroundColor: "#4caf50", '&:hover': { backgroundColor: '#45a049' } }}>Set True</Button>
                            <Button onClick={() => { setResult(false); setActionDialogOpen(false); }} variant="contained" sx={{ backgroundColor: "#f44336", '&:hover': { backgroundColor: '#da190b' } }}>Set False</Button>
                        </>
                    )}
                </DialogActions>
            </Dialog>


    </>
}
