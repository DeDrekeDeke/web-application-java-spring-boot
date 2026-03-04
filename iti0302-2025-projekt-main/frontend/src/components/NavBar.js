import { useState } from 'react';
import { NavLink } from 'react-router-dom';
import {
  AppBar,
  Toolbar,
  Box,
  IconButton,
  Drawer,
  List,
  ListItemButton,
  useMediaQuery,
  Menu,
  MenuItem,
  Collapse,
} from '@mui/material';
import { Menu as MenuIcon, Close, ExpandLess, ExpandMore } from '@mui/icons-material';
import { useAuth } from '../contexts/authProvider';

const NavBar = () => {
  const {user, isAuthenticated} = useAuth()
  const [open, setOpen] = useState(false);
  const [submenuAnchor, setSubmenuAnchor] = useState(null);
  const [mobileSubOpen, setMobileSubOpen] = useState(false);
  const isMobile = useMediaQuery('(max-width:768px)');

  const navItems = [
    { name: 'Home', path: '/' },
    { name: 'Inventory', path: '/inventory' },
    { name: 'Shop', path: '/shop' },

    ...(isAuthenticated ? [{name: 'Profile', path: '/profile'}, {
      name: 'Bets',
      submenu: [{ name: 'Topics', path: '/bets' },{ name: 'Create Bet', path: '/bets/create' }]
    }] : [{name: "Bets", path: '/bets'}])
  ];

  const handleSubmenuOpen = (event) => setSubmenuAnchor(event.currentTarget);
  const handleSubmenuClose = () => setSubmenuAnchor(null);

  return (
    <>
      <AppBar
        position="static"
        sx={{
          backgroundColor: '#232323',
          boxShadow: '0 4px 6px rgba(0,0,0,0.3)'
        }}
      >
        <Toolbar sx={{ display: 'flex', justifyContent: 'space-between', px: 2 }}>

          {isMobile ? (
            <IconButton onClick={() => setOpen(true)} sx={{ color: '#fff' }}>
              <MenuIcon />
            </IconButton>
          ) : (
            <Box sx={{ width: 40 }}></Box>
          )}

          <Box sx={{ display: 'flex', justifyContent: 'center', flexGrow: 1 }}>
            {isMobile ? (
              <Box sx={{ color: '#fff', fontWeight: 'bold' }}>Kartech</Box>
            ) : (
              <Box sx={{ display: 'flex' }}>
                {navItems.map(item =>
                  item.submenu ? (
                    <Box
                      key={item.name}
                      onClick={handleSubmenuOpen}
                      sx={{
                        cursor: 'pointer',
                        color: '#fff',
                        p: '0.5rem 2rem',
                        borderRadius: '60px',
                        '&:hover': { color: '#f760e7', backgroundColor: 'rgba(255,255,255,0.1)' }
                      }}
                    >
                      {item.name}
                    </Box>
                  ) : (
                    <NavLink key={item.name} to={item.path} style={{ textDecoration: 'none' }}>
                      {({ isActive }) => (
                        <Box sx={{
                          color: '#fff',
                          p: '0.5rem 2.5rem',
                          borderRadius: '60px',
                          backgroundColor: isActive ? '#797979' : 'transparent',
                          '&:hover': { color: '#f760e7' }
                        }}>
                          {item.name}
                        </Box>
                      )}
                    </NavLink>
                  )
                )}

                {isAuthenticated &&
                  <Menu
                    anchorEl={submenuAnchor}
                    open={Boolean(submenuAnchor)}
                    onClose={handleSubmenuClose}
                    PaperProps={{ sx: { backgroundColor: '#232323', color: '#fff' } }}
                  >
                    {navItems.find(i => i.name === 'Bets').submenu.map(sub => (
                      <MenuItem
                        key={sub.name}
                        onClick={handleSubmenuClose}
                        sx={{ '&:hover': { color: '#f760e7' } }}
                        component={NavLink}
                        to={sub.path}
                      >
                        {sub.name}
                      </MenuItem>
                    ))}
                  </Menu>



              }

              </Box>
            )}
          </Box>

          <Box
            sx={{
              display: 'flex',
              gap: 1.5,
              justifyContent: 'flex-end',
              alignItems: 'center',
              width: 120,
              whiteSpace: 'nowrap'
            }}
          >

            {isAuthenticated && <>
            <Box>
              <Box sx={{ color: '#fff', fontWeight: 'bold' }}>
                Karbux: <span className="text-green-400">{(user.balance / 100).toFixed(2)}</span>
              </Box>
              <Box sx={{ color: '#b5b5b5' }}>
                Free Today: {(user["freeToday"] / 100).toFixed(2)}
              </Box>
            </Box>



        </>}

          </Box>
        </Toolbar>
      </AppBar>

      <Drawer
        open={open}
        onClose={() => setOpen(false)}
        PaperProps={{ sx: { width: 260, backgroundColor: '#232323' } }}
      >
        <IconButton
          onClick={() => setOpen(false)}
          sx={{ position: 'absolute', right: 16, top: 16, color: '#fff', zIndex: 1 }}
        >
          <Close />
        </IconButton>

        <List sx={{ pt: 8 }}>
          {navItems.map(item =>
            item.submenu ? (
              <Box key={item.name}>
                <ListItemButton
                  onClick={() => setMobileSubOpen(!mobileSubOpen)}
                  sx={{ color: '#fff', mx: 2 }}
                >
                  {item.name}
                  {mobileSubOpen ? <ExpandLess sx={{ ml: 'auto' }} /> : <ExpandMore sx={{ ml: 'auto' }} />}
                </ListItemButton>

                <Collapse in={mobileSubOpen} timeout="auto" unmountOnExit>
                  {item.submenu.map(sub => (
                    <NavLink key={sub.name} to={sub.path} style={{ textDecoration: 'none' }}>
                      <ListItemButton
                        sx={{
                          color: '#fff',
                          pl: 6,
                          '&:hover': { color: '#f760e7' }
                        }}
                        onClick={() => setOpen(false)}
                      >
                        {sub.name}
                      </ListItemButton>
                    </NavLink>
                  ))}
                </Collapse>
              </Box>
            ) : (
              <NavLink
                key={item.name}
                to={item.path}
                onClick={() => setOpen(false)}
                style={{ textDecoration: 'none' }}
              >
                <ListItemButton
                  sx={{
                    color: '#fff',
                    mx: 2,
                    mb: 1,
                    '&:hover': {
                      color: '#f760e7',
                      backgroundColor: 'rgba(247,96,231,0.1)'
                    }
                  }}
                >
                  {item.name}
                </ListItemButton>
              </NavLink>
            )
          )}
        </List>
      </Drawer>
    </>
  );
};

export default NavBar;
